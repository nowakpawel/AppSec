package com.nowakpawel.signed_webhook_lab.integrity;

import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WebhookHmacTest {

    @Test
    void changingDecisionInvalidatesOriginalTag() throws GeneralSecurityException {
        var key = new SecretKeySpec(
                "test-key-for-local-lab-only".getBytes(UTF_8),
                "HmacSHA256"
        );

        byte[] originalBody = "{\"applicationId:\"42,\"decision\":\"REJECTED\"}".getBytes(UTF_8);
        byte[] changedBody = "{\"applicationId:\"42,\"decision\":\"APPROVED\"}".getBytes(UTF_8);

        byte[] receivedTag = hmac(key, originalBody);
        var verifier = new WebhookVerifier(key);

        assertTrue(verifier.verify(originalBody, receivedTag));
        assertFalse(verifier.verify(changedBody, receivedTag));
    }

    private static byte[] hmac(SecretKeySpec key, byte[] body) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(key);
        return mac.doFinal(body);
    }
}
