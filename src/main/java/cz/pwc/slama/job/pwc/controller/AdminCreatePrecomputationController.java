package cz.pwc.slama.job.pwc.controller;

import cz.pwc.slama.job.pwc.service.RoutePrecomputationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Admin controller for route precomputation operations.
 * Used to generate SQL scripts with precomputed routes.
 */
@RestController
@RequestMapping("/admin/routes")
@RequiredArgsConstructor
@Slf4j
public class AdminCreatePrecomputationController {

    private final RoutePrecomputationService precomputationService;

    /**
     * Generates SQL script with all precomputed routes.
     * This is a long-running operation that should be executed once.
     *
     * @param outputPath path where to save the SQL script (optional, defaults to ./V2__precomputed_route_data.sql)
     * @return response with generation status
     */
    @PostMapping("/generate-sql")
    public ResponseEntity<Map<String, String>> generatePrecomputedRoutes(
            @RequestParam(defaultValue = "V2__precomputed_route_data.sql") String outputPath) {

        log.info("Starting SQL script generation to: {}", outputPath);

        try {
            precomputationService.generatePrecomputedRoutesScript(outputPath);

            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "SQL script generated successfully",
                "outputPath", outputPath
            ));
        } catch (Exception e) {
            log.error("Error generating SQL script", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "status", "error",
                "message", "Failed to generate SQL script: " + e.getMessage()
            ));
        }
    }
}

