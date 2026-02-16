package cz.pwc.slama.job.pwc.controller;

import cz.pwc.slama.job.pwc.dto.RouteResponse;
import cz.pwc.slama.job.pwc.service.PrecomputedRoutingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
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
@Tag(name = "Routing v2 (Precomputed)", description = "High-performance routing using precomputed routes from database.")
@Validated
public class RoutingPrecomputedController {

    private final PrecomputedRoutingService precomputedRoutingService;

    @Operation(
            summary = "Find shortest land route using precomputed data (Fast)",
            description = "Retrieves the shortest land route from origin to destination using precomputed database records. " +
                    "Much faster than v1 (1-5ms vs variable). " +
                    "Accepts country codes in cca3 format (e.g., CZE, DEU, ITA) in any case (uppercase, lowercase, mixed-case). " +
                    "Returns ordered list of country codes representing the route."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Route found successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RouteResponse.class),
                            examples = @ExampleObject(
                                    name = "Success Example",
                                    value = "{\"route\": [\"CZE\", \"AUT\", \"ITA\"]}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "No route found or invalid country code",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Error Example",
                                    value = "{\"error\": \"No land route found from USA to AUS\"}"
                            )
                    )
            )
    })
    @GetMapping("/{origin}/{destination}")
    public RouteResponse getRoute(
            @Parameter(
                    description = "Origin country code in cca3 format (e.g., CZE, DEU). Case-insensitive.",
                    example = "CZE",
                    required = true
            )
            @Pattern(regexp = "^[a-zA-Z]{3}$", message = "Origin must be exactly 3 alphabetic characters")
            @PathVariable String origin,
            @Parameter(
                    description = "Destination country code in cca3 format (e.g., ITA, FRA). Case-insensitive.",
                    example = "ITA",
                    required = true
            )
            @Pattern(regexp = "^[a-zA-Z]{3}$", message = "Destination must be exactly 3 alphabetic characters")
            @PathVariable String destination) {
        origin = origin.toUpperCase();
        destination = destination.toUpperCase();
        List<String> route = precomputedRoutingService.findRoute(origin, destination);
        return new RouteResponse(route);
    }
}

