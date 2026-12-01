package com.nowakpawel.signed_webhook_lab;

import com.nowakpawel.signed_webhook_lab.integrity.WebhookVerifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import javax.crypto.spec.SecretKeySpec;

import static java.nio.charset.StandardCharsets.UTF_8;

@SpringBootApplication
public class SignedWebhookApplication {
    public static void main(String[] args) {
        SpringApplication.run(SignedWebhookApplication.class, args);
    }

    @Bean
    WebhookVerifier webhookVerifier(@Value("${webhook.secret}") String secret) {
        var key = new SecretKeySpec(secret.getBytes((UTF_8)), "HmacSHA256");
        return new WebhookVerifier(key);
    }
 }