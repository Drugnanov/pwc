package cz.pwc.slama.job.pwc.controller;

import cz.pwc.slama.job.pwc.dto.RouteResponse;
import cz.pwc.slama.job.pwc.service.RoutingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for routing using BFS algorithm (Version 1).
 * This endpoint computes routes on-the-fly using Breadth-First Search.
 *
 * Alternative: See {@link RoutingPrecomputedController} for faster lookup-based approach.
 */
@RestController
@RequestMapping("/routing")
@RequiredArgsConstructor
public class RoutingController {

    private final RoutingService routingService;

    @GetMapping("/{origin}/{destination}")
    public RouteResponse getRoute(
            @PathVariable String origin,
            @PathVariable String destination) {
        origin = origin.toUpperCase();
        destination = destination.toUpperCase();
        List<String> route = routingService.findRoute(origin, destination);
        return new RouteResponse(route);
    }
}

