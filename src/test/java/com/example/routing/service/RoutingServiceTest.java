package com.example.routing.service;

import com.example.routing.exception.CountryNotFoundException;
import com.example.routing.exception.NoRouteFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Elvin Aliyev
 * @date 2026.02.15
 */
class RoutingServiceTest {

    private RoutingService routingService;

    @BeforeEach
    void setUp() {
        Map<String, Set<String>> graph = Map.of(
                "CZE", Set.of("AUT"),
                "AUT", Set.of("CZE", "ITA"),
                "ITA", Set.of("AUT"),
                "ISL", Set.of()
        );

        routingService = new RoutingService(graph);
    }

    @Test
    @DisplayName("Should find direct route")
    void shouldFindDirectRoute() {
        List<String> route = routingService.findRoute("CZE", "AUT");
        assertEquals(List.of("CZE", "AUT"), route);
    }

    @Test
    @DisplayName("Should find multi-step route")
    void shouldFindMultiStepRoute() {
        List<String> route = routingService.findRoute("CZE", "ITA");
        assertEquals(List.of("CZE", "AUT", "ITA"), route);
    }

    @Test
    @DisplayName("Should return same country if origin equals destination")
    void shouldReturnSameCountryIfOriginEqualsDestination() {
        List<String> route = routingService.findRoute("CZE", "CZE");
        assertEquals(List.of("CZE"), route);
    }

    @Test
    @DisplayName("Should throw when origin country does not exist")
    void shouldThrowWhenOriginDoesNotExist() {
        assertThrows(CountryNotFoundException.class,
                () -> routingService.findRoute("XXX", "ITA"));
    }

    @Test
    @DisplayName("Should throw when destination country does not exist")
    void shouldThrowWhenDestinationDoesNotExist() {
        assertThrows(CountryNotFoundException.class,
                () -> routingService.findRoute("CZE", "XXX"));
    }

    @Test
    @DisplayName("Should throw when no route exists")
    void shouldThrowWhenNoRouteExists() {
        assertThrows(NoRouteFoundException.class,
                () -> routingService.findRoute("CZE", "ISL"));
    }

    @Test
    @DisplayName("Should throw when origin is isolated country")
    void shouldThrowWhenOriginIsIsolated() {
        assertThrows(NoRouteFoundException.class,
                () -> routingService.findRoute("ISL", "CZE"));
    }

    @Test
    @DisplayName("Should normalize input to uppercase")
    void shouldNormalizeInput() {
        List<String> route = routingService.findRoute("cze", "ita");
        assertEquals(List.of("CZE", "AUT", "ITA"), route);
    }

    @Test
    @DisplayName("Should throw when origin is blank")
    void shouldThrowWhenOriginBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> routingService.findRoute(" ", "ITA"));
    }

    @Test
    @DisplayName("Should throw when destination is blank")
    void shouldThrowWhenDestinationBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> routingService.findRoute("CZE", " "));
    }

    @Test
    @DisplayName("Should throw when origin is null")
    void shouldThrowWhenOriginNull() {
        assertThrows(IllegalArgumentException.class,
                () -> routingService.findRoute(null, "ITA"));
    }

    @Test
    @DisplayName("Should throw when destination is null")
    void shouldThrowWhenDestinationNull() {
        assertThrows(IllegalArgumentException.class,
                () -> routingService.findRoute("CZE", null));
    }

    @Test
    @DisplayName("Should return shortest path when multiple routes exist")
    void shouldReturnShortestPathWhenMultipleRoutesExist() {

        Map<String, Set<String>> graph = Map.of(
                "CZE", Set.of("AUT", "POL"),
                "AUT", Set.of("CZE", "ITA"),
                "POL", Set.of("CZE", "DEU"),
                "DEU", Set.of("POL", "AUT"),
                "ITA", Set.of("AUT")
        );

        RoutingService service = new RoutingService(graph);

        List<String> route = service.findRoute("CZE", "ITA");

        assertEquals(List.of("CZE", "AUT", "ITA"), route);
    }

}
