package com.nowakpawel.actuator_health_lab.health;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GrantDatabaseHealthIndicatorTest {
    @Autowired
    GrantDatabaseHealthIndicator indicator;

    @Test
    void includesDatabaseHostInInternalHealthDetails() {
        var health = indicator.health();

        assertEquals("lab-grant-db.example-invalid", health.getDetails().get("host"));
    }

}