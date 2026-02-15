package com.example.routing.rest;

import com.example.routing.dto.RouteResponse;
import com.example.routing.service.RoutingService;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author Elvin Aliyev
 * @date 2026.02.15
 */
@RestController
@RequestMapping("/routing")
public class RoutingController {


    private final RoutingService routingService;

    public RoutingController(RoutingService routingService) {
        this.routingService = routingService;
    }


    @GetMapping("/{origin}/{destination}")
    public RouteResponse getRoute(
            @PathVariable
            @Pattern(regexp = "^[A-Za-z]{3}$",
                    message = "Country code must be exactly 3 letters")
            String origin,

            @PathVariable
            @Pattern(regexp = "^[A-Za-z]{3}$",
                    message = "Country code must be exactly 3 letters")
            String destination) {

        return new RouteResponse(
                routingService.findRoute(origin, destination)
        );
    }
}
