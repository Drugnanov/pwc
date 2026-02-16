package cz.pwc.slama.job.pwc.repository;

import cz.pwc.slama.job.pwc.model.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CountryRepository extends JpaRepository<Country, String> {
}

