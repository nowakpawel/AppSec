package com.nowakpawel.signed_webhook_lab.web.controller;

import com.nowakpawel.signed_webhook_lab.decision.GrantDecisionStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static com.nowakpawel.signed_webhook_lab.decision.GrantDecisionStore.Status.APPROVED;
import static com.nowakpawel.signed_webhook_lab.decision.GrantDecisionStore.Status.PENDING;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "webhook.secret=test-key-for-local-lab-only"
)

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GrantDecisionWebhookIntegrationTest {
    private final String TOP_SECRET = "test-key-for-local-lab-only";
    private final byte[] APPROVED_BODY = "{\"applicationId\":42,\"decision\":\"APPROVED\"}".getBytes(StandardCharsets.UTF_8);
    private final byte[] REJECTED_BODY = "{\"applicationId\":42,\"decision\":\"REJECTED\"}".getBytes(StandardCharsets.UTF_8);

    @LocalServerPort
    private int port;

    @Autowired
    private GrantDecisionStore decisions;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void acceptAnAuthenticatedApprovalAndUpdatesTheApplication() throws Exception {
        assertEquals(PENDING, decisions.statusOf(42L));

        var response = postDecision(APPROVED_BODY, tagFor(APPROVED_BODY));

        assertEquals(204, response.statusCode());
        assertEquals(APPROVED, decisions.statusOf(42L));
    }

    @Test
    void rejectsAnAlteredDecisionAndKeepsTheApplicationPanding() throws Exception {
        assertEquals(PENDING, decisions.statusOf(42L));

        String originalTag = tagFor(REJECTED_BODY);
        var response = postDecision(APPROVED_BODY, originalTag);

        assertEquals(403, response.statusCode());
        assertEquals(PENDING, decisions.statusOf(42L));
    }

    @Test
    void rejectsAnUnsignedDecisionAndKeepsTheApplicationPending() throws Exception {
        var response = postDecision(APPROVED_BODY, null);
        assertEquals(403, response.statusCode());
        assertEquals(PENDING, decisions.statusOf(42L));
    }

    //private methods
    private HttpResponse<Void> postDecision(byte[] body, String tag) throws Exception {
        var request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/webhooks/grant-decisions"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(body));

        if (tag != null) {
            request.header("X-Signature", tag);
        }

        return client.send(request.build(), HttpResponse.BodyHandlers.discarding());
    }

    private String tagFor(byte[] body) throws Exception {
        var key = new SecretKeySpec(TOP_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        var mac = Mac.getInstance("HmacSHA256");
        mac.init(key);

        return HexFormat.of().formatHex(mac.doFinal(body));
    }
}