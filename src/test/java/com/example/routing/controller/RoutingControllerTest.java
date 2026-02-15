package com.example.routing.controller;

import com.example.routing.exception.CountryNotFoundException;
import com.example.routing.exception.GlobalExceptionHandler;
import com.example.routing.exception.NoRouteFoundException;
import com.example.routing.rest.RoutingController;
import com.example.routing.service.RoutingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


/**
 * @author Elvin Aliyev
 * @date 2026.02.15
 */
@WebMvcTest(RoutingController.class)
@Import(GlobalExceptionHandler.class)
class RoutingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoutingService routingService;

    @Test
    @DisplayName("Should return route when path exists")
    void shouldReturnRoute() throws Exception {

        when(routingService.findRoute("CZE", "ITA"))
                .thenReturn(List.of("CZE", "AUT", "ITA"));

        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"))
                .andExpect(jsonPath("$.route[2]").value("ITA"));
    }

    @Test
    @DisplayName("Should return 404 when country not found")
    void shouldReturn404WhenCountryNotFound() throws Exception {

        when(routingService.findRoute("XXX", "ITA"))
                .thenThrow(new CountryNotFoundException("XXX"));

        mockMvc.perform(get("/routing/XXX/ITA"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Country not found: XXX"));
    }

    @Test
    @DisplayName("Should return 400 when no route exists")
    void shouldReturn400WhenNoRoute() throws Exception {

        when(routingService.findRoute("USA", "CHN"))
                .thenThrow(new NoRouteFoundException("USA", "CHN"));

        mockMvc.perform(get("/routing/USA/CHN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("No land route between USA and CHN"));
    }

    @Test
    void shouldReturn400WhenOriginInvalidFormat() throws Exception {

        mockMvc.perform(get("/routing/AAAA/ITA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .exists());
    }

    @Test
    void shouldReturn400WhenDestinationInvalidFormat() throws Exception {

        mockMvc.perform(get("/routing/CZE/12"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .exists());
    }
}

