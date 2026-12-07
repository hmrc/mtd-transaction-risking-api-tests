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

package uk.gov.hmrc.api.specs.support

import play.api.libs.json.{JsObject, Json}
import scala.io.Source
import scala.util.Using

object TestData {
  val vrn                                 = "123456789"
  val reportId                            = "f2fb30e5-4ab6-42a9-b3c1-c00000000001"
  val rdsCorrelationId                    = "E9F65715BBC9222477B27074804BBDD5C73CDE62F84D8B00CFD05B883534AF3D"
  val presentedDateTime                   = "2026-06-09T10:30:00Z"
  val bearerToken                         = "local-api-test-token"
  val defaultHeaders: Map[String, String] = Map(
    "Accept"        -> "application/vnd.hmrc.1.0+json",
    "Content-Type"  -> "application/json",
    "Authorization" -> s"Bearer $bearerToken"
  )

  val noFeedbackWelshBody: String =
    "Nid yw hwn yn wiriad cyflawn o'ch datganiad nac yn gardarnhad bod eich datganiad yn gywir. " +
      "Nid yw eich datganiad wedi'i gyflwyno ar y cam hwn."

  def resource(name: String): String = Using.resource(Source.fromResource(name))(_.mkString)

  def validVatReturn(periodKey: String = "18AD"): JsObject =
    Json.parse(resource("requests/valid-vat-return.json")).as[JsObject] ++ Json.obj("periodKey" -> periodKey)
}
