package dk.greenhour.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * DMI Weather Client — Milestone 3 stub.
 *
 * The DMI Open Data forecast API requires an API key on all endpoints
 * that are currently publicly documented. Rather than block data polling
 * on DMI availability, wind speed is derived from the production mix
 * data already fetched from EnergiDataService (wind share fraction).
 *
 * A proper DMI integration using an API key will be added in a later
 * milestone once a key is obtained from:
 *   https://opendatadocs.dmi.govcloud.dk/en/Authentication
 *
 * The polling service handles an empty list gracefully — the
 * forecastWindSpeedMs field will simply be null in the snapshot.
 */
@Slf4j
@Component
public class DmiWeatherClient {

    public List<WindObservation> fetchWindObservations(String priceArea) {
        log.debug("DMI wind client: returning empty (no API key configured). " +
                  "Wind share is derived from EnergiDataService production data instead.");
        return Collections.emptyList();
    }

    public record WindObservation(LocalDateTime hour, Double windSpeedMs) {}
}
