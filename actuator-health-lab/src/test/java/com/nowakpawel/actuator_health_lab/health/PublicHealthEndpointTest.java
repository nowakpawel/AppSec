package com.nowakpawel.actuator_health_lab.health;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PublicHealthEndpointTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void anonymousClientReceivesOnlyUpStatusWhenPortalIsHealthy() throws Exception {
        var response = get("/actuator/health");

            assertEquals(200, response.statusCode());
            assertEquals(
                    objectMapper.readTree("""
                           {"status": "UP"}"""),
                    objectMapper.readTree(response.body())
            );
        }


    @Test
    void anonymousClientCannotReadGrantDatabaseHealth() throws Exception {
        var response = get("/actuator/health/grantDatabase");

        assertEquals(404, response.statusCode());
        assertFalse(response.body().contains("lab-grant-db.example.invalid"));
    }

    @Test
    void actuatorIndexListsOnlyHealthLinksAndItself() throws Exception {
        var response = get("/actuator");

        assertEquals(200, response.statusCode());

        String base = "http://localhost:" + port + "/actuator";
        String expected = """
                {
                    "_links": {
                        "self":     {"href": "%1$s", "templated": false},
                        "health":     {"href": "%1$s/health", "templated": false},
                        "health-path":     {"href": "%1$s/health/{*path}", "templated": true}
                    }
                }
                """.formatted(base);
        assertEquals(objectMapper.readTree(expected), objectMapper.readTree(response.body()));
    }

    @ParameterizedTest(name = "Anonymous GET {0} return 404")
    @ValueSource(strings = {
            "/actuator/env",
            "/actuator/beans",
            "/actuator/metrics",
            "/actuator/mappings",
    })
    void managementEndpointUnavailableToAnonymousClient(String path) throws Exception {
        var response = get(path);
        assertEquals(404, response.statusCode());
    }

    private HttpResponse<String> get(String path) throws Exception {
        var request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET()
                .build();

        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }
}
