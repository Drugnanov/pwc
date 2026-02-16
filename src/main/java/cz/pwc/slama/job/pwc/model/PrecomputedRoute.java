package cz.pwc.slama.job.pwc.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity for storing precomputed routes between countries.
 * This approach trades computation time for storage space.
 */
@Entity
@Table(name = "precomputed_routes", indexes = {
    @Index(name = "idx_origin_destination", columnList = "origin_country,destination_country", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrecomputedRoute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "origin_country", nullable = false, length = 3)
    private String originCountry;

    @Column(name = "destination_country", nullable = false, length = 3)
    private String destinationCountry;

    /**
     * Comma-separated list of country codes representing the route.
     * Example: "CZE,AUT,ITA"
     */
    @Column(name = "route_path", nullable = false, length = 1000)
    private String routePath;

    @Column(name = "route_length", nullable = false)
    private Integer routeLength;

    public PrecomputedRoute(String originCountry, String destinationCountry, String routePath, Integer routeLength) {
        this.originCountry = originCountry;
        this.destinationCountry = destinationCountry;
        this.routePath = routePath;
        this.routeLength = routeLength;
    }
}

