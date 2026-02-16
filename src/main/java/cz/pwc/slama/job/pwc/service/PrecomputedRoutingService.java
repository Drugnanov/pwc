package cz.pwc.slama.job.pwc.service;

import cz.pwc.slama.job.pwc.exception.NoRouteFoundException;
import cz.pwc.slama.job.pwc.model.PrecomputedRoute;
import cz.pwc.slama.job.pwc.repository.PrecomputedRouteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * Service for finding routes using precomputed data.
 * This is a faster approach that trades computation time for storage space.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PrecomputedRoutingService {

    private final PrecomputedRouteRepository precomputedRouteRepository;

    /**
     * Finds route using precomputed data (O(1) database lookup).
     *
     * @param origin origin country code
     * @param destination destination country code
     * @return list of country codes representing the route
     * @throws NoRouteFoundException if no route exists
     */
    public List<String> findRoute(String origin, String destination) {

        log.debug("Looking up precomputed route from {} to {}", origin, destination);

        PrecomputedRoute route = precomputedRouteRepository
                .findByOriginCountryAndDestinationCountry(origin, destination)
                .orElseThrow(() -> new NoRouteFoundException(
                        "No land route found from " + origin + " to " + destination));

        // Parse comma-separated route path
        return Arrays.asList(route.getRoutePath().split(","));
    }

    /**
     * Gets route length without parsing the full path.
     *
     * @param origin origin country code
     * @param destination destination country code
     * @return number of countries in the route
     * @throws NoRouteFoundException if no route exists
     */
    public int getRouteLength(String origin, String destination) {

        PrecomputedRoute route = precomputedRouteRepository
                .findByOriginCountryAndDestinationCountry(origin, destination)
                .orElseThrow(() -> new NoRouteFoundException(
                        "No land route found from " + origin + " to " + destination));

        return route.getRouteLength();
    }
}

