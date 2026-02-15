package com.example.routing.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
/**
 * @author Elvin Aliyev
 * @date 2026.02.15
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "countries.data.enabled=false"
)
class RoutingIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void shouldReturnSingleRouteWhenJourneyPossible() {

        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        url("/routing/CZE/ITA"),
                        String.class
                );

        assertThat(response.getStatusCode().value()).isEqualTo(200);

        assertThat(response.getBody())
                .contains("\"route\"")
                .contains("CZE")
                .contains("AUT")
                .contains("ITA");

        assertThat(response.getBody())
                .containsOnlyOnce("CZE")
                .containsOnlyOnce("AUT")
                .containsOnlyOnce("ITA");
    }

    @Test
    void shouldReturnSingleCountryWhenOriginEqualsDestination() {

        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        url("/routing/CZE/CZE"),
                        String.class
                );

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody())
                .contains("\"route\"")
                .contains("CZE");
    }

    @Test
    void shouldReturn400WhenNoLandRouteExists() {

        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        url("/routing/CZE/ISL"),
                        String.class
                );

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody())
                .contains("No land route");
    }

    @Test
    void shouldReturn404WhenCountryDoesNotExist() {

        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        url("/routing/XXX/ITA"),
                        String.class
                );

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody())
                .contains("Country not found");
    }

    @TestConfiguration
    static class TestGraphConfig {

        @Bean
        public Map<String, Set<String>> countryGraph() {
            return Map.of(
                    "CZE", Set.of("AUT"),
                    "AUT", Set.of("CZE", "ITA"),
                    "ITA", Set.of("AUT"),
                    "ISL", Set.of()
            );
        }
    }

    @Test
    void shouldReturn400WhenOriginHasInvalidFormat() {

        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        url("/routing/AAAA/ITA"),
                        String.class
                );

        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    void shouldReturn400WhenDestinationHasInvalidFormat() {

        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        url("/routing/CZE/1A"),
                        String.class
                );

        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }

}

