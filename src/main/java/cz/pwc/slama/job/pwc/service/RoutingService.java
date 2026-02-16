package cz.pwc.slama.job.pwc.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.pwc.slama.job.pwc.exception.NoRouteFoundException;
import cz.pwc.slama.job.pwc.model.Country;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class RoutingService {

    private Map<String, List<String>> borderMap;

    @PostConstruct
    public void init() throws IOException {
        log.info("Loading countries data...");
        // Load countries from the JSON file in assignment folder
        File countriesFile = new File("assignment/countries.json");

        // Create ObjectMapper directly - no need for dependency injection
        ObjectMapper objectMapper = new ObjectMapper();
        List<Country> countries = objectMapper.readValue(
            countriesFile,
            new TypeReference<List<Country>>() {}
        );

        // Build a map of country code to its borders for O(1) lookup
        borderMap = new HashMap<>();
        for (Country country : countries) {
            if (country.getCca3() != null) {
                borderMap.put(
                    country.getCca3(),
                    country.getBorders() != null ? country.getBorders() : Collections.emptyList()
                );
            }
        }
        log.info("Loaded {} countries", borderMap.size());
    }

    /**
     * Finds the shortest land route from origin to destination using BFS algorithm.
     * BFS guarantees the shortest path in an unweighted graph.
     *
     * @param origin      origin country code (cca3)
     * @param destination destination country code (cca3)
     * @return list of country codes representing the route
     * @throws NoRouteFoundException if no land route exists
     */
    public List<String> findRoute(String origin, String destination) {
        // Validate input countries exist
        if (!borderMap.containsKey(origin)) {
            throw new NoRouteFoundException("Origin country not found: " + origin);
        }
        if (!borderMap.containsKey(destination)) {
            throw new NoRouteFoundException("Destination country not found: " + destination);
        }

        // If origin equals destination, return single country
        if (origin.equals(destination)) {
            return List.of(origin);
        }

        // BFS to find shortest path
        Queue<String> queue = new LinkedList<>();
        Map<String, String> parentMap = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.offer(origin);
        visited.add(origin);
        parentMap.put(origin, null);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            // Check if we reached the destination
            if (current.equals(destination)) {
                return reconstructPath(parentMap, origin, destination);
            }

            // Explore neighbors (bordering countries)
            List<String> borders = borderMap.get(current);
            for (String neighbor : borders) {
                if (!visited.contains(neighbor) && borderMap.containsKey(neighbor)) {
                    visited.add(neighbor);
                    parentMap.put(neighbor, current);
                    queue.offer(neighbor);
                }
            }
        }

        // No route found
        throw new NoRouteFoundException(
            "No land route found from " + origin + " to " + destination
        );
    }

    /**
     * Reconstructs the path from origin to destination using the parent map.
     */
    private List<String> reconstructPath(Map<String, String> parentMap, String origin, String destination) {
        LinkedList<String> path = new LinkedList<>();
        String current = destination;

        while (current != null) {
            path.addFirst(current);
            current = parentMap.get(current);
        }

        return path;
    }

    /**
     * Checks if two countries share a border.
     * This method is used for testing route continuity.
     *
     * @param country1 first country code
     * @param country2 second country code
     * @return true if countries share a border, false otherwise
     */
    public boolean areCountriesBordering(String country1, String country2) {
        List<String> borders = borderMap.get(country1);
        return borders != null && borders.contains(country2);
    }
}

