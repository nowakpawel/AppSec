package com.nowakpawel.actuator_health_lab.health;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class GrantDatabaseHealthIndicator implements HealthIndicator {
    private final boolean available;

    public GrantDatabaseHealthIndicator(@Value("${lab.grant-database.available}") boolean available) {
        this.available = available;
    }

    @Override
    public Health health() {
        Health.Builder builder = available ? Health.up() : Health.down();

        return builder.withDetail("host", "lab-grant-db.example-invalid").build();
    }
}
