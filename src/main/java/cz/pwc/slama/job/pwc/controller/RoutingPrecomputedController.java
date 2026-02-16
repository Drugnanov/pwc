package cz.pwc.slama.job.pwc.controller;

import cz.pwc.slama.job.pwc.dto.RouteResponse;
import cz.pwc.slama.job.pwc.service.PrecomputedRoutingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for routing using precomputed routes (Version 2).
 * This endpoint uses database lookup instead of BFS computation.
 */
@RestController
@RequestMapping("/routing/v2")
@RequiredArgsConstructor
public class RoutingPrecomputedController {

    private final PrecomputedRoutingService precomputedRoutingService;

    @GetMapping("/{origin}/{destination}")
    public RouteResponse getRoute(
            @PathVariable String origin,
            @PathVariable String destination) {
        origin = origin.toUpperCase();
        destination = destination.toUpperCase();
        List<String> route = precomputedRoutingService.findRoute(origin, destination);
        return new RouteResponse(route);
    }
}

