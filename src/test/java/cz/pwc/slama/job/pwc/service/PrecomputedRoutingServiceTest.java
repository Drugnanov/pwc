package cz.pwc.slama.job.pwc.service;

import cz.pwc.slama.job.pwc.exception.NoRouteFoundException;
import cz.pwc.slama.job.pwc.model.PrecomputedRoute;
import cz.pwc.slama.job.pwc.repository.PrecomputedRouteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrecomputedRoutingServiceTest {

    @Mock
    private PrecomputedRouteRepository precomputedRouteRepository;

    @InjectMocks
    private PrecomputedRoutingService precomputedRoutingService;

    private PrecomputedRoute testRoute;

    @BeforeEach
    void setUp() {
        testRoute = new PrecomputedRoute();
        testRoute.setOriginCountry("CZE");
        testRoute.setDestinationCountry("ITA");
        testRoute.setRoutePath("CZE,AUT,ITA");
        testRoute.setRouteLength(3);
    }

    @Test
    void testFindRoute_Success() {
        // Given
        when(precomputedRouteRepository.findByOriginCountryAndDestinationCountry("CZE", "ITA"))
                .thenReturn(Optional.of(testRoute));

        // When
        List<String> route = precomputedRoutingService.findRoute("CZE", "ITA");

        // Then
        assertNotNull(route);
        assertEquals(3, route.size());
        assertEquals("CZE", route.get(0));
        assertEquals("AUT", route.get(1));
        assertEquals("ITA", route.get(2));
    }

    @Test
    void testFindRoute_NotFound() {
        // Given
        when(precomputedRouteRepository.findByOriginCountryAndDestinationCountry("USA", "AUS"))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoRouteFoundException.class, () ->
                precomputedRoutingService.findRoute("USA", "AUS"));
    }

    @Test
    void testFindRoute_SameCountry() {
        // Given
        PrecomputedRoute sameCountryRoute = new PrecomputedRoute();
        sameCountryRoute.setOriginCountry("DEU");
        sameCountryRoute.setDestinationCountry("DEU");
        sameCountryRoute.setRoutePath("DEU");
        sameCountryRoute.setRouteLength(1);

        when(precomputedRouteRepository.findByOriginCountryAndDestinationCountry("DEU", "DEU"))
                .thenReturn(Optional.of(sameCountryRoute));

        // When
        List<String> route = precomputedRoutingService.findRoute("DEU", "DEU");

        // Then
        assertEquals(1, route.size());
        assertEquals("DEU", route.get(0));
    }

    @Test
    void testGetRouteLength_Success() {
        // Given
        when(precomputedRouteRepository.findByOriginCountryAndDestinationCountry("CZE", "ITA"))
                .thenReturn(Optional.of(testRoute));

        // When
        int length = precomputedRoutingService.getRouteLength("CZE", "ITA");

        // Then
        assertEquals(3, length);
    }

    @Test
    void testGetRouteLength_NotFound() {
        // Given
        when(precomputedRouteRepository.findByOriginCountryAndDestinationCountry("USA", "AUS"))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoRouteFoundException.class, () ->
                precomputedRoutingService.getRouteLength("USA", "AUS"));
    }
}

