package cz.pwc.slama.job.pwc.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.pwc.slama.job.pwc.model.Country;
import cz.pwc.slama.job.pwc.repository.CountryRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CountryDataLoaderService {

    private final CountryRepository countryRepository;
    private final ObjectMapper objectMapper;

    @PostConstruct
    @Transactional
    public void loadCountriesFromJson() throws IOException {
        log.info("Loading countries data from JSON file...");

        // Load from classpath resources
        var resource = getClass().getClassLoader().getResourceAsStream("data/countries.json");

        if (resource == null) {
            log.error("Countries file not found in resources/data/countries.json");
            throw new IOException("Countries file not found in resources/data/countries.json");
        }

        List<Country> countries = objectMapper.readValue(
            resource,
            new TypeReference<List<Country>>() {}
        );

        // Filter out countries without cca3 and ensure borders is not null
        countries = countries.stream()
            .filter(country -> {
                if (!StringUtils.hasText(country.getCca3())) {
                    log.warn("Skipping country with missing or empty cca3 code: {}", country.getName());
                    return false;
                }
                return true;
            })
            .peek(country -> {
                // Ensure borders is not null
                if (country.getBorders() == null) {
                    country.setBorders(Collections.emptyList());
                }
                // Extract commonName from name object
                if (country.getName() != null && StringUtils.hasText(country.getName().getCommon())) {
                    country.setCommonName(country.getName().getCommon());
                } else {
                    log.warn("Country {} has missing name.common", country.getCca3());
                }
            })
            .toList();

        // Save all countries to database
        countryRepository.saveAll(countries);

        log.info("Successfully loaded {} countries to database", countries.size());
    }
}

