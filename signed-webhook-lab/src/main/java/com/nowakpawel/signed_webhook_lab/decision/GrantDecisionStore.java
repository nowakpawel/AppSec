package com.nowakpawel.signed_webhook_lab.decision;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class GrantDecisionStore {
    public enum Status {
        PENDING, APPROVED, REJECTED
    }

    private final ConcurrentMap<Long, Status> decisions = new ConcurrentHashMap<>();

    public GrantDecisionStore() {
        decisions.put(42L, Status.PENDING);
    }

    public Status statusOf(long applicationId) {
        return decisions.get(applicationId);
    }

    public boolean update(long applicationId, Status decision) {
        return decisions.replace(applicationId, decision) != null;
    }
}
