package com.nowakpawel.signed_webhook_lab.integrity;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Objects;

public class WebhookVerifier {
    private final SecretKey key;

    public WebhookVerifier(SecretKey key) {
        this.key = Objects.requireNonNull(key);
    }

    public boolean verify(byte[] body, byte[] receiveTag) throws GeneralSecurityException {
        if (body == null || receiveTag == null) {
            return false;
        }

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(key);
        byte[] expectedTag = mac.doFinal(body);

        return MessageDigest.isEqual(expectedTag, receiveTag);
    }

}
