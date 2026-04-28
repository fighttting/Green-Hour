package dk.greenhour.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configures the Springdoc OpenAPI (Swagger UI) metadata.
 *
 * Swagger UI is available at: http://localhost:8080/swagger-ui.html
 * Raw OpenAPI JSON at:        http://localhost:8080/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI greenHourOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Green Hour API")
                        .description("""
                                Smart Device Timing for a Cleaner Denmark.
                                
                                This API allows you to:
                                - Manage user accounts and household devices
                                - View real-time and forecast electricity prices and CO₂ intensity
                                - Get optimal device start-time recommendations
                                - Track energy usage, cost savings, and CO₂ footprint
                                
                                **External data sources:**
                                - [EnergiDataService](https://energidataservice.dk) – spot prices, CO₂, production mix
                                - [DMI Open Data](https://dmigw.govcloud.dk) – wind forecast
                                - [CO2 Signal](https://co2signal.com) – real-time carbon intensity (optional key)
                                """)
                        .version("0.2.0")
                        .contact(new Contact()
                                .name("Green Hour Team")
                                .email("dev@greenhour.dk"))
                        .license(new License()
                                .name("MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local development"),
                        new Server().url("http://api:8080").description("Docker Compose")
                ));
    }
}
