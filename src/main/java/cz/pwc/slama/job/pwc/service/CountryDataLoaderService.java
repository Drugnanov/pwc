package cz.pwc.slama.job.pwc.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.pwc.slama.job.pwc.model.Country;
import cz.pwc.slama.job.pwc.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CountryDataLoaderService implements ApplicationRunner {

    private final CountryRepository countryRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        loadCountriesFromJson();
    }

    private void loadCountriesFromJson() throws IOException {
        // Check if data is already loaded (e.g., via Flyway migration)
        if (countryRepository.count() > 0) {
            log.info("Countries data already loaded in database (count: {}), skipping JSON load",
                    countryRepository.count());
            return;
        }

        log.info("Loading countries data from JSON file...");

        var resource = getClass().getClassLoader().getResourceAsStream("data/countries.json");

        if (resource == null) {
            log.error("Countries file not found in resources/data/countries.json");
            throw new IOException("Countries file not found in resources/data/countries.json");
        }

        List<Country> countries = objectMapper.readValue(
            resource,
            new TypeReference<List<Country>>() {}
        );

        countries = countries.stream()
            .filter(country -> {
                if (!StringUtils.hasText(country.getCca3())) {
                    log.warn("Skipping country with missing or empty cca3 code: {}", country.getName());
                    return false;
                }
                return true;
            })
            .peek(country -> {
                country.setCca3(country.getCca3().toUpperCase());

                if (country.getBorders() == null) {
                    country.setBorders(Collections.emptyList());
                } else {
                    country.setBorders(
                        country.getBorders().stream()
                            .map(String::toUpperCase)
                            .toList()
                    );
                }

                if (country.getName() != null && StringUtils.hasText(country.getName().getCommon())) {
                    country.setCommonName(country.getName().getCommon());
                } else {
                    log.debug("Country {} has missing name.common", country.getCca3());
                }
            })
            .toList();

        // Save all countries to database
        countryRepository.saveAll(countries);

        log.info("Successfully loaded {} countries to database", countries.size());
    }
}

