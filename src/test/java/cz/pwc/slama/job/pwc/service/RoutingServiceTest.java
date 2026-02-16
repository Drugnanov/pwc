package cz.pwc.slama.job.pwc.service;

import cz.pwc.slama.job.pwc.exception.NoRouteFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RoutingServiceTest {

    @Autowired
    private RoutingService routingService;

    @ParameterizedTest(name = "{0} -> {1}: {3}")
    @MethodSource("provideRoutingTestCases")
    void testFindRoute(String origin, String destination, List<String> expectedRoute, @SuppressWarnings("unused") String description) {
        // When
        List<String> route = routingService.findRoute(origin, destination);

        // Then
        assertNotNull(route);
        assertEquals(expectedRoute, route);
        System.out.println("Route from " + origin + " to " + destination + ": " + route);
    }

    private static Stream<Arguments> provideRoutingTestCases() {
        return Stream.of(
            Arguments.of("CZE", "ITA", List.of("CZE", "AUT", "ITA"), "Czech Republic to Italy"),
            Arguments.of("CZE", "CZE", List.of("CZE"), "Same country"),
            Arguments.of("ESP", "CHN", List.of("ESP", "FRA", "DEU", "POL", "RUS", "CHN"), "Spain to China"),
            Arguments.of("DEU", "FRA", List.of("DEU", "FRA"), "Germany to France (direct border)"),
            Arguments.of("POL", "SVK", List.of("POL", "SVK"), "Poland to Slovakia (direct border)")
        );
    }

    @Test
    void testFindRoute_NoLandRoute() {
        // When & Then
        assertThrows(NoRouteFoundException.class,
                () -> routingService.findRoute("USA", "AUS"));
    }

    @Test
    void testFindRoute_InvalidCountry() {
        // When & Then
        assertThrows(NoRouteFoundException.class,
                () -> routingService.findRoute("XXX", "YYY"));
    }
}

