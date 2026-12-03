# mtd-transaction-risking-api-tests

ScalaTest API tests for [VAT Assist](https://github.com/hmrc/mtd-transaction-risking)
The local suite covers feedback, acknowledgement, validation, OpenAPI contracts and RSD and NRS retries.

## Pre-requisites

Use JDK 17 and sbt. For local tests, clone the service, the 
[stub](https://github.com/hmrc/mtd-transaction-risking-stub) and this repository into the same parent directory 
Leave port 9860 free for WireMock

## Tests

### Local

Start MongoDB on port 27017 if it is not already running

```bash
docker run --rm -d -p 27017:27017 --name mongo percona/percona-server-mongodb:6.0
```

Run each command in a separate terminal from the repository shown

```bash
# mtd-transaction-risking-stub
sbt "run 9859"

# mtd-transaction-risking with retries enabled
sbt -Dconfig.file="$PWD/../mtd-transaction-risking-api-tests/conf/application.retry-api-tests.conf" "run 9858"

# mtd-transaction-risking with the External Test stubs enabled
sbt -Dconfig.file="$PWD/../mtd-transaction-risking-api-tests/conf/application.stubbed-api-tests.conf" "run 9861"
```

Once all three services are running, run the full local suite from this repository 

```bash
./run-tests.sh local
```
### QA and Staging

Run `DeployedSuccessSpec` from this repository on a runner connected to the target environment

```bash
export TXR_TEST_VRN=123456789
export TXR_TEST_VAT_RETURN_FILE="$PWD/src/test/resources/requests/valid-vat-return.json"

# QA
sbt -Denvironment=qa "testOnly uk.gov.hmrc.api.remote.DeployedSuccessSpec"

# Staging
sbt -Denvironment=staging "testOnly uk.gov.hmrc.api.remote.DeployedSuccessSpec"
```

## Scalafmt

Check all project files are formatted as expected as follows:

```bash
sbt scalafmtCheckAll scalafmtSbtCheck
```

Format `*.sbt` and `project/*.scala` files as follows:

```bash
sbt scalafmtSbt
```

## License

This code is open source software licensed under the [Apache 2.0 License]("http://www.apache.org/licenses/LICENSE-2.0.html").
