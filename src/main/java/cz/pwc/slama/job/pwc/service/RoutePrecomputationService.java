package cz.pwc.slama.job.pwc.service;

import cz.pwc.slama.job.pwc.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Service for generating SQL INSERT script with precomputed routes.
 * This generates all possible routes between countries and stores them as SQL inserts.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RoutePrecomputationService {

    private final CountryRepository countryRepository;
    private final RoutingService routingService;

    /**
     * Generates SQL INSERT script with all precomputed routes.
     * This should be run once to generate the initial data.
     *
     * @param outputPath path where to save the SQL script
     * @throws IOException if file writing fails
     */
    public void generatePrecomputedRoutesScript(String outputPath) throws IOException {
        log.info("Starting route precomputation...");

        List<String> allCountries = countryRepository.findAll().stream()
                .map(country -> country.getCca3())
                .sorted()
                .toList();

        log.info("Found {} countries to process", allCountries.size());

        Path path = Paths.get(outputPath);
        int routeCount = 0;
        int errorCount = 0;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path.toFile()))) {
            writer.write("-- Insert precomputed routes\n");
            writer.write("INSERT INTO precomputed_routes (origin_country, destination_country, route_path, route_length) VALUES\n");

            boolean firstRoute = true;

            for (String origin : allCountries) {
                for (String destination : allCountries) {
                    try {
                        // Find route using existing BFS algorithm
                        List<String> route = routingService.findRoute(origin, destination);
                        String routePath = String.join(",", route);
                        int routeLength = route.size();

                        if (!firstRoute) {
                            writer.write(",\n");
                        }
                        firstRoute = false;

                        writer.write(String.format("    ('%s', '%s', '%s', %d)",
                                origin, destination, routePath, routeLength));

                        routeCount++;

                        if (routeCount % 100 == 0) {
                            log.info("Processed {} routes...", routeCount);
                        }

                    } catch (Exception e) {
                        log.debug("No route from {} to {}: {}", origin, destination, e.getMessage());
                        errorCount++;
                    }
                }
            }

            writer.write(";\n\n");
            writer.write("-- Summary:\n");
            writer.write("-- Total routes: " + routeCount + "\n");
            writer.write("-- Skipped (no route): " + errorCount + "\n");
        }

        log.info("Route precomputation completed!");
        log.info("Generated {} routes, skipped {} (no route found)", routeCount, errorCount);
        log.info("SQL script saved to: {}", path.toAbsolutePath());
    }
}

