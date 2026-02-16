package cz.pwc.slama.job.pwc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Schema(description = "Response containing the calculated route between two countries")
public class RouteResponse {

    @Schema(
            description = "Ordered list of country codes (cca3 format) representing the shortest land route from origin to destination",
            example = "[\"CZE\", \"AUT\", \"ITA\"]"
    )
    private List<String> route;
}

