# A02 - Security Misconfiguration - What should a public health check reveal?

The Alder Grant Foundation uses an external monitor to check whether its grant portal is available. The monitor needs an anonymous endpoint that reports `UP` or `DOWN`.
The portal also keeps diagnostic information about its dependencies, including a database hostname. That information should stay inside the application. 

## Results
| Anonymous request | Observed result |
| --- | --- |
| `GET /actuator/health` with the database available | `200` and axactly `{"status": "UP"}` |
| `GET /actuator/health` with the database unavailable  | `503` and axactly `{"status": "DOWN"}` |
| `GET /actuator/health/grantDatabase`   | `404` with an empty body. |
| `GET /actuator`  | `200` with discovery links for `self`, `health` and `health-path`. The response contains no database hostname.  |
| `GET /actuator/env`, `/actuator/beans`, `/actuator/metrics`, `/actuator/mappings`  | `404` for each request.|

## What the test proves?
The `GrantDatabaseHealthIndicator` includes the fictional hostname `lab-grant-db.example-invalid` in its diagnostic details. A positive control calls the indicator inside the application and verifies that the hostname is present.

The [integration test for the public response](https://github.com/nowakpawel/AppSec/blob/9358e60fc46f542365b74826ab797b783338bee9/actuator-health-lab/src/test/java/com/nowakpawel/actuator_health_lab/health/PublicHealthEndpointTest.java#L29-L36) starts the full application on a random port and sends an anonymous HTTP request. It checks the HTTP status and compares the entire parsed JSON object with `{"status":"UP"}`. An extra field causes the assertion to fail.

Both CI runs below used the same commit.


| Configuration | CI result |
| --- | --- |
| Deployment configuration | [Passed](https://github.com/nowakpawel/AppSec/actions/runs/47315263346). The public response contained only the health status. |
| `negative-control` profile | [Failed as expected](https://github.com/nowakpawel/AppSec/actions/runs/47315700065/job/144982056665). The request still returned `200` and the portal was still `UP`, but the response also included `components.grantDatabase.details.host`. The JSON comparison detected the disclosure. |


The [deployment configuration](src/main/resources/application.yaml) explicitly exposes only `health`, sets `show-details` and `show-components` to `never`, and disables the liveness and readiness probes. The [negative-control profile](src/test/resources/application-negative-control.yml) sets both visibility options to `always` for the test run.

## Manual verification
From `actuator-health-lab`, start the application with Java 21.

```bash
./mvnw spring-boot:run
```

In a second terminal, request the public health endpoint:

```bash
curl -i http://localhost:8080/actuator/health
```
Recorded local response:

```
http
HTTP/1.1 200
Content-Type: application/vnd.spring-boot.actuator.v3+json
Date: Sat, 04 Dec 2026 15:25:06 GMT

{"status":"UP"}
```

Stop the application with `Ctrl+C`, then restart it with the simulated database unavailable:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--lab.grant-database.available=false" 
```

Repeat the same `curl -i` request. Recorded local response:
```http
HTTP/1.1 503 
Content-Type: application/vnd.spring-boot.actuator.v3+json
Transfer-Encoding: chunked
Date: Sat, 04 Dec 2026 15:47:20 GMT
Connection: close

{"status":"DOWN"}
```

## Run the tests
Run the deployment configuration from `actuator-health-lab`:

```bash
./mvnw clean test
```
To reproduce the expected assertion failure, run the same public response test with the negative-control profile:


```bash
SPRING_PROFILES_ACTIVE=negative-control ./mvnw \
'-Dtest=PublicHealthEndpointTest#anonymousClientReceivesOnlyUpStatusWhenPortalIsHealthy' test
```

## Known limits
The database indicator simulates availability through a configuration property. The lab covers anonymous HTTP requests only on the application's own port. 
A separate management port, TLS and diagnostic access for authenticated users are outside the scope.
