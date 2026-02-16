package cz.pwc.slama.job.pwc.service;

import cz.pwc.slama.job.pwc.exception.NoRouteFoundException;
import cz.pwc.slama.job.pwc.model.Country;
import cz.pwc.slama.job.pwc.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class RoutingService {

    private final CountryRepository countryRepository;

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
        Optional<Country> originCountry = countryRepository.findById(origin);
        Optional<Country> destinationCountry = countryRepository.findById(destination);

        if (originCountry.isEmpty()) {
            throw new NoRouteFoundException("Origin country not found: " + origin);
        }
        if (destinationCountry.isEmpty()) {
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

            // Get borders from database
            Optional<Country> currentCountry = countryRepository.findById(current);
            if (currentCountry.isPresent()) {
                List<String> borders = currentCountry.get().getBorders();

                // Explore neighbors (bordering countries)
                for (String neighbor : borders) {
                    if (!visited.contains(neighbor) && countryRepository.existsById(neighbor)) {
                        visited.add(neighbor);
                        parentMap.put(neighbor, current);
                        queue.offer(neighbor);
                    }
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
        Optional<Country> country = countryRepository.findById(country1);
        return country.isPresent() && country.get().getBorders().contains(country2);
    }
}

