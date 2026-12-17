/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.api.specs

import com.github.tomakehurst.wiremock.client.WireMock.*
import uk.gov.hmrc.api.specs.support.TestData

class HttpBoundarySpec extends BaseSpec {
  Feature("HTTP routing and request parsing") {

    // Omits version Accept Header and checks rejection before authentication
    Scenario("Return 406 when the API version Accept header is missing") {
      val response = api.feedback(
        headers = TestData.defaultHeaders - "Accept"
      )

      response.status                     shouldBe 406
      (response.json \ "code").as[String] shouldBe "ACCEPT_HEADER_INVALID"

      assertNotCalled("/auth/authorise")
    }

    // Verify RDS rejection is mapped to correct API error
    Scenario("Return 400 when RDS rejects a correctly formatted correlation ID") {
      val unrecognisedCorrelationId = "0" * 64

      val response = api.acknowledge(
        correlationId = unrecognisedCorrelationId
      )

      assertError(response, 400, "ACKNOWLEDGEMENT_VALIDATION_FAILED")

      (response.json \ "message").as[String] shouldBe
        "The acknowledgement request failed validation"

      downstream.server.verify(
        1,
        postRequestedFor(
          urlPathEqualTo("/rds/assessments/acknowledge"))
          .withRequestBody(containing(unrecognisedCorrelationId))
      )

      Thread.sleep(500)

      assertNotCalled("/acknowledge")
      assertNotCalled("/rsd/receive-and-store")
      assertNotCalled("/nrs-orchestrator/submission")
    }

    // send incomplete JSON over HTTP and checks that the body parse rejects it
    Scenario("Reject malformed JSON with 400") {
      val response = api.rawFeedback("{\"periodKey\":")

      response.status shouldBe 400

      assertNotCalled(s"/internal/validate/${TestData.vrn}")
      assertNotCalled("/rds/assessments/generate")
    }

    // Execises application authentication failure without using Gov-Test-Scenario
    Scenario("Return 401 when auth rejects an invalid acknowledgement bearer token") {
      val invalidAuthorization = "Bearer invalid-api-test-token"

      downstream.server.stubFor(
        post(urlPathEqualTo("/auth/authorise"))
          .withHeader("Authorization", equalTo(invalidAuthorization))
          .atPriority(0)
          .willReturn(
            aResponse()
              .withStatus(401)
              .withHeader(
                "WWW-Authenticate",
                "MDTP detail=\"InvalidBearerToken\""
              )
          )
      )

      val response = api.acknowledge(
        headers = TestData.defaultHeaders.updated(
          "Authorization",
          invalidAuthorization
        )
      )

      assertError(response, 401, "INVALID_CREDENTIALS")
      (response.json \ "message").as[String] shouldBe "Invalid Authentication information provided"

      downstream.server.verify(
        1,
        postRequestedFor(urlPathEqualTo("/auth/authorise"))
          .withHeader("Authorization", equalTo(invalidAuthorization))
      )

      assertNotCalled("/SASLogon/oauth/token")
      assertNotCalled("/rds/assessments/acknowledge")
      assertNotCalled("/acknowledge")
      assertNotCalled("/rsd/receive-and-store")
      assertNotCalled("/nrs-orchestrator/submission")
    }

    // Reject an incorrectly sized correlation ID before downstream processing
    Scenario("Return 400 when the acknowledgement correlation ID is shorter than 64 characters") {
      val invalidCorrelationId = TestData.rdsCorrelationId.dropRight(1)

      val response = api.acknowledge(
        correlationId = invalidCorrelationId
      )

      assertError(response, 400, "CORRELATION_ID_INVALID")

      (response.json \ "message").as[String] shouldBe
        "The provided correlation ID is invalid"

      assertNotCalled("/SASLogon/oauth/token")
      assertNotCalled("/rds/assessments/acknowledge")
      assertNotCalled("/acknowledge")
      assertNotCalled("/rsd/receive-and-store")
      assertNotCalled("/nrs-orchestrator/submission")
    }
  }
}
