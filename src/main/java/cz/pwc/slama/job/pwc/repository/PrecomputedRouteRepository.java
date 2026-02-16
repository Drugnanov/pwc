package cz.pwc.slama.job.pwc.repository;

import cz.pwc.slama.job.pwc.model.PrecomputedRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PrecomputedRouteRepository extends JpaRepository<PrecomputedRoute, Long> {

    /**
     * Finds a precomputed route between origin and destination.
     *
     * @param originCountry origin country code
     * @param destinationCountry destination country code
     * @return optional precomputed route
     */
    Optional<PrecomputedRoute> findByOriginCountryAndDestinationCountry(String originCountry, String destinationCountry);
}

