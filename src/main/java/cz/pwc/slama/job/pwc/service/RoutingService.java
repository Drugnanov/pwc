package cz.pwc.slama.job.pwc.service;

import cz.pwc.slama.job.pwc.config.CacheConfig;
import cz.pwc.slama.job.pwc.exception.NoRouteFoundException;
import cz.pwc.slama.job.pwc.model.Country;
import cz.pwc.slama.job.pwc.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class RoutingService {

    private final CountryRepository countryRepository;

    /**
     * Finds the shortest land route from origin to destination using BFS algorithm.
     * Results are cached.
     *
     * @param origin      origin country code (cca3)
     * @param destination destination country code (cca3)
     * @return list of country codes representing the route
     * @throws NoRouteFoundException if no land route exists
     */
    @Cacheable(value = CacheConfig.ROUTE_CACHE, key = "#origin + '-' + #destination")
    public List<String> findRoute(String origin, String destination) {
        // Normalize input to uppercase
        String normalizedOrigin = origin.toUpperCase();
        String normalizedDestination = destination.toUpperCase();

        log.info("Computing route from {} to {}", normalizedOrigin, normalizedDestination);
        validateCountriesExist(normalizedOrigin, normalizedDestination);

        if (normalizedOrigin.equals(normalizedDestination)) {
            return List.of(normalizedOrigin);
        }

        Map<String, String> parentMap = performBreadthFirstSearch(normalizedOrigin, normalizedDestination);
        return reconstructPath(parentMap, normalizedDestination);
    }

    private void validateCountriesExist(String origin, String destination) {
        if (!countryRepository.existsById(origin)) {
            throw new NoRouteFoundException("Origin country not found: " + origin);
        }
        if (!countryRepository.existsById(destination)) {
            throw new NoRouteFoundException("Destination country not found: " + destination);
        }
    }

    private Map<String, String> performBreadthFirstSearch(String origin, String destination) {
        Queue<String> explorationQueue = new LinkedList<>();
        Map<String, String> parentMap = new HashMap<>();
        Set<String> visitedCountries = new HashSet<>();

        explorationQueue.offer(origin);
        visitedCountries.add(origin);
        parentMap.put(origin, null);

        while (!explorationQueue.isEmpty()) {
            String currentCountry = explorationQueue.poll();

            if (currentCountry.equals(destination)) {
                return parentMap;
            }

            exploreNeighboringCountries(currentCountry, visitedCountries, parentMap, explorationQueue);
        }

        throw new NoRouteFoundException(
            "No land route found from " + origin + " to " + destination
        );
    }

    private void exploreNeighboringCountries(String currentCountry,
                                              Set<String> visitedCountries,
                                              Map<String, String> parentMap,
                                              Queue<String> explorationQueue) {
        Optional<Country> country = countryRepository.findById(currentCountry);

        if (country.isEmpty()) {
            return;
        }

        List<String> borderingCountries = country.get().getBorders();

        for (String neighborCountry : borderingCountries) {
            if (!visitedCountries.contains(neighborCountry)) {
                visitedCountries.add(neighborCountry);
                parentMap.put(neighborCountry, currentCountry);
                explorationQueue.offer(neighborCountry);
            }
        }
    }

    private List<String> reconstructPath(Map<String, String> parentMap, String destination) {
        LinkedList<String> path = new LinkedList<>();
        String currentCountry = destination;

        while (currentCountry != null) {
            path.addFirst(currentCountry);
            currentCountry = parentMap.get(currentCountry);
        }

        return path;
    }
}

