package cz.pwc.slama.job.pwc.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "countries")
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Country {

    @Id
    private String cca3;

    @Column(name = "common_name")
    private String commonName;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "country_borders", joinColumns = @JoinColumn(name = "country_code"))
    @Column(name = "border_code")
    private List<String> borders = new ArrayList<>();

    // Transient field for JSON deserialization only
    @Transient
    @JsonProperty("name")
    private CountryName name;
}
