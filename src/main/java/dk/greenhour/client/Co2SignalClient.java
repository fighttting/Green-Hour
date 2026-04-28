package dk.greenhour.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;
import java.util.Map;
import java.util.Optional;

/**
 * Client for the Electricity Maps API (formerly CO2 Signal).
 *
 * API base URL: https://api.electricitymaps.com/v3
 * Auth header:  auth-token: <your-key>
 *
 * Zone mappings for Denmark:
 *   DK1 → "DK-DK1"
 *   DK2 → "DK-DK2"
 *
 * Endpoint used: GET /carbon-intensity/latest?zone=DK-DK1
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Co2SignalClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${greenhour.api.co2signal.base-url}")
    private String baseUrl;

    @Value("${greenhour.api.co2signal.api-key:}")
    private String apiKey;

    private static final Map<String, String> ZONE_MAP = Map.of(
            "DK1", "DK-DK1",
            "DK2", "DK-DK2"
    );

    /**
     * Returns the current carbon intensity (gCO₂eq/kWh) for a zone.
     * Returns empty if no API key is configured or the request fails.
     */
    public Optional<Double> fetchCarbonIntensity(String priceArea) {
        if (apiKey == null || apiKey.isBlank()) {
            log.debug("Electricity Maps API key not configured – skipping.");
            return Optional.empty();
        }

        String zone = ZONE_MAP.getOrDefault(priceArea, "DK-DK2");
        String url  = baseUrl + "/carbon-intensity/latest?zone=" + zone;

        try {
            log.debug("Fetching CO2 intensity from Electricity Maps for zone {}", zone);

            Co2Response response = webClientBuilder.build()
                    .get()
                    .uri(URI.create(url))
                    .header("auth-token", apiKey)
                    .retrieve()
                    .bodyToMono(Co2Response.class)
                    .block();

            if (response == null || response.carbonIntensity() == null) return Optional.empty();

            log.info("Electricity Maps CO2 for {}: {} gCO₂/kWh", zone, response.carbonIntensity());
            return Optional.of(response.carbonIntensity());

        } catch (Exception e) {
            log.warn("Electricity Maps request failed for {}: {}", priceArea, e.getMessage());
            return Optional.empty();
        }
    }

    // ── Response types ────────────────────────────────────────────────────────

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Co2Response(
            @JsonProperty("carbonIntensity") Double carbonIntensity,
            @JsonProperty("datetime")        String datetime,
            @JsonProperty("zone")            String zone) {}
}
