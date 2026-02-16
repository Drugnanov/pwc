package cz.pwc.slama.job.pwc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * DTO class for mapping the "name" object from JSON.
 * JSON structure: { "name": { "common": "...", "official": "..." } }
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CountryName {
    private String common;
    private String official;
}

