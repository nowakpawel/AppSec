package com.nowakpawel.signed_webhook_lab.web.controller;

import com.nowakpawel.signed_webhook_lab.decision.GrantDecisionStore;
import com.nowakpawel.signed_webhook_lab.integrity.WebhookVerifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.JsonNodeException;
import tools.jackson.databind.json.JsonMapper;

import java.security.GeneralSecurityException;
import java.util.HexFormat;

@RestController
public class GrantDecisionWebhookController {
    private final WebhookVerifier webhookVerifier;
    private final JsonMapper jsonMapper;
    private final GrantDecisionStore decisions;

    private record GrantDecisionPayload(Long applicationId, String decision) {}

    public GrantDecisionWebhookController(WebhookVerifier webhookVerifier, JsonMapper jsonMapper,
                                          GrantDecisionStore decisions) {
        this.webhookVerifier = webhookVerifier;
        this.jsonMapper = jsonMapper;
        this.decisions = decisions;
    }

    @PostMapping(path = "/webhooks/grant-decisions", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> receive(@RequestBody byte[] body, @RequestHeader(name = "X-Signature", required = false) String signature) throws GeneralSecurityException {
        if (signature == null || signature.length() != 64) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        byte[] receivedTag;
        try {
            receivedTag = HexFormat.of().parseHex(signature);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (!webhookVerifier.verify(body, receivedTag)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        GrantDecisionPayload payload;
        try {
            payload = jsonMapper.readValue(body, GrantDecisionPayload.class);
        } catch (JacksonException e) {
            return ResponseEntity.badRequest().build();
        }

        if (payload == null || payload.applicationId() == null || payload.decision() == null) {
            return ResponseEntity.badRequest().build();
        }

        GrantDecisionStore.Status decision;

        switch(payload.decision()) {
            case "APPROVED" -> decision = GrantDecisionStore.Status.APPROVED;
            case "REJECTED" -> decision = GrantDecisionStore.Status.REJECTED;

            default -> {
                return ResponseEntity.badRequest().build();
            }
        }

        if (!decisions.update(payload.applicationId(), decision)) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.noContent().build();
    }
}
