# Can an altered webhook approve a grant application?
In this fictional grant portal, a review committee sends its decision to `POST /webhooks/grant-decisions`. The portal and the committee share a secret.
The portal verifies an HMAC-SHA-256 tag over the raw request body before it updates the application.

## Integration test results
Application 42 starts each test in the `PENDING` state. All three requests carry the same `APPROVED` body. Only the `X-Signature` header changes.

| Tag sent with the request | HTTP Response | Application Status after the request |
|---|---|---|
| Valid tag for the `APPROVED` body | 204 No Content | `APPROVED` |
| Original tag for the `REJECTED` body | 403 Forbidden | `PENDING`
| Header omitted | 403 Forbidden | `PENDING` |

The test sends real HTTP requests to a Spring Boot server running on a random port. After each response, it reads the application's status from the in-memory store. This also checks for a bug where the sever updates the decisions before returning `403`. 

[View the integration test](src/test/java/com/nowakpawel/signedwebhook/web/controller/GrantDecisionWebhookIntegrationTest.java)

Run it from the lab directory

```bash
mvn -Dtest=GrantDecisionWebhookIntegrationTest test
```

## Manual verification with curl
Start the portal in one terminal with the local demo secret:
```bash
WEBHOOK_SECRET='test-key-for-local-lab-only' mvn spring-boot:run
```
In a second terminal, prepare a `REJECTED` decision and calculate its tag:

```bash
url='http://localhost:8080/webhooks/grant-decisions'
secret='test-key-for-local-lab-only'
original='{"applicationId":42,"decision":"REJECTED"}'
altered='{"applicationId":42,"decision":"APPROVED"}'

tag=$(printf '%s' "$original" | openssl dgst -sha256 -hmac "$secret" -binary | xxd -p -c 32)
```
Send the original decision. Expected response `204 No Content`.

```bash
curl -i "$url" \
-H 'Content-Type: application/json' \
-H "X-Signature: $tag" \
--data-binary "$original"
```

Change the decision to `APPROVED` and reuse the original tag.
Expected response: `403 Forbidden`.

```bash
curl -i "$url" \
-H 'Content-Type: application./json' \
-H "X-Signature: $tag" \
--data-binary "$altered"
```

Send the same `APPROVED` body again, this time without the `X-Signature` header.

```bash
curl -i "url" \
-H 'Content-Type: application/json' \
--data-binary "altered"
```


One detail I found while testing with Postman: formatting the JSON changed the bytes covered by the HMAC. The verifier rejected the reformatted request even though the decision still read `REJECTED`. The commands above use `printf '%s'` to avoid adding a trailing newline and send the exact bytes used to calculate the tag. 