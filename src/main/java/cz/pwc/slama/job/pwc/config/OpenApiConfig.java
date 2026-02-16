package cz.pwc.slama.job.pwc.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration for API documentation.
 * Swagger UI will be available at: /swagger-ui.html
 * OpenAPI JSON spec will be available at: /v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI countryRoutingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Country Routing Service API")
                        .description("REST API pro výpočet nejkratších pozemních tras mezi zeměmi.\n\n" +
                                "Aplikace nabízí dva přístupy:\n" +
                                "- **v1**: On-demand výpočet pomocí BFS algoritmu\n" +
                                "- **v2**: Rychlejší vyhledávání pomocí předpočítaných tras\n\n" +
                                "API akceptuje kódy zemí ve formátu cca3 (např. CZE, DEU, ITA) " +
                                "v libovolné velikosti písmen (uppercase, lowercase, mixed-case).")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("PWC Backend Team")
                                .email("support@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.example.com")
                                .description("Production Server (placeholder)")
                ));
    }
}

