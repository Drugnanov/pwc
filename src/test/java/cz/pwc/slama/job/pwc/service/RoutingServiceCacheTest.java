package cz.pwc.slama.job.pwc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for caching functionality in RoutingService.
 */
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RoutingServiceCacheTest {

    @Autowired
    private RoutingService routingService;

    @Autowired
    private CacheManager cacheManager;

    @Test
    void testCacheIsUsedForRepeatedCalls() {
        cacheManager.getCacheNames().forEach(cacheName ->
                cacheManager.getCache(cacheName).clear()
        );

        List<String> route1 = routingService.findRoute("CZE", "ITA");
        assertNotNull(route1);
        assertEquals("CZE", route1.get(0));
        assertEquals("ITA", route1.get(route1.size() - 1));

        var cache = cacheManager.getCache("routes");
        assertNotNull(cache);

        var cachedValue = cache.get("CZE-ITA", List.class);
        assertNotNull(cachedValue, "Route should be cached");
        assertEquals(route1, cachedValue);

        List<String> route2 = routingService.findRoute("CZE", "ITA");
        assertSame(route1, route2, "Should return the same cached instance");
    }

    @Test
    void testDifferentRoutesAreCachedSeparately() {
        cacheManager.getCacheNames().forEach(cacheName ->
                cacheManager.getCache(cacheName).clear()
        );

        List<String> routeCzeIta = routingService.findRoute("CZE", "ITA");
        List<String> routeDeuFra = routingService.findRoute("DEU", "FRA");

        assertNotEquals(routeCzeIta, routeDeuFra);

        // Verify both are cached
        var cache = cacheManager.getCache("routes");
        assertNotNull(cache.get("CZE-ITA"));
        assertNotNull(cache.get("DEU-FRA"));
    }
}

