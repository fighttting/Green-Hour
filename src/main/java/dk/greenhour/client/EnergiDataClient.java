package dk.greenhour.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

/**
 * Client for EnergiDataService — with correct field names per official API docs.
 *
 * DayAheadPrices:  TimeDK / TimeUTC  (NOT HourDK/HourUTC)
 * CO2Emis:         Minutes5DK / CO2Emission
 * CO2EmisProg:     Minutes5DK / CO2Emission  (same field name as CO2Emis)
 * Forecasts_5Min:  Minutes5DK / ForecastDayAhead  (filter by ForecastType)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EnergiDataClient {

    private static final ZoneId DK_ZONE = ZoneId.of("Europe/Copenhagen");
    private final WebClient.Builder webClientBuilder;

    @Value("${greenhour.api.energidata.base-url}")
    private String baseUrl;

    // ── Day-Ahead Prices ─────────────────────────────────────────────────────
    // Fields: TimeDK, TimeUTC, PriceArea, DayAheadPriceDKK (DKK/MWh)

    public List<DayAheadRecord> fetchDayAheadPrices(String priceArea) {
        try {
            String url = baseUrl + "/dataset/DayAheadPrices"
                    + "?limit=48"
                    + "&filter=" + encode("{\"PriceArea\":\"" + priceArea + "\"}");
            DayAheadResponse resp = get(url, DayAheadResponse.class);
            if (resp == null || resp.records() == null) return Collections.emptyList();
            log.info("DayAheadPrices: {} records for {}", resp.records().size(), priceArea);
            return resp.records();
        } catch (Exception e) {
            log.error("DayAheadPrices failed for {}: {}", priceArea, e.getMessage());
            return Collections.emptyList();
        }
    }

    // ── CO₂ Historical ───────────────────────────────────────────────────────
    // Fields: Minutes5DK, Minutes5UTC, PriceArea, CO2Emission

    public List<Co2Record> fetchCo2History(String priceArea) {
        try {
            String url = baseUrl + "/dataset/CO2Emis"
                    + "?limit=288"
                    + "&filter=" + encode("{\"PriceArea\":\"" + priceArea + "\"}");
            Co2Response resp = get(url, Co2Response.class);
            if (resp == null || resp.records() == null) return Collections.emptyList();
            log.info("CO2Emis: {} records for {}", resp.records().size(), priceArea);
            return resp.records();
        } catch (Exception e) {
            log.error("CO2Emis failed for {}: {}", priceArea, e.getMessage());
            return Collections.emptyList();
        }
    }

    // ── CO₂ Prognosis (forecast) ─────────────────────────────────────────────
    // Fields: Minutes5DK, Minutes5UTC, PriceArea, CO2Emission (same as CO2Emis!)

    public List<Co2ProgRecord> fetchCo2Forecast(String priceArea) {
        try {
            String url = baseUrl + "/dataset/CO2EmisProg"
                    + "?limit=576"
                    + "&filter=" + encode("{\"PriceArea\":\"" + priceArea + "\"}");
            Co2ProgResponse resp = get(url, Co2ProgResponse.class);
            if (resp == null || resp.records() == null) return Collections.emptyList();
            log.info("CO2EmisProg: {} records for {}", resp.records().size(), priceArea);
            return resp.records();
        } catch (Exception e) {
            log.error("CO2EmisProg failed for {}: {}", priceArea, e.getMessage());
            return Collections.emptyList();
        }
    }

    // ── Wind Forecast (Forecasts_5Min) ───────────────────────────────────────
    // Fields: Minutes5DK, ForecastType, ForecastDayAhead (MW)
    // Filter: ForecastType in [WindOnshore, WindOffshore]

    public List<WindForecastRecord> fetchWindForecast() {
        try {
            // Fetch onshore and offshore separately to avoid compound filter issues
            List<WindForecastRecord> onshore = fetchWindByType("WindOnshore");
            List<WindForecastRecord> offshore = fetchWindByType("WindOffshore");
            List<WindForecastRecord> all = new java.util.ArrayList<>(onshore);
            all.addAll(offshore);
            log.info("Forecasts_5Min: {} records (onshore: {}, offshore: {})",
                    all.size(), onshore.size(), offshore.size());
            return all;
        } catch (Exception e) {
            log.error("Forecasts_5Min failed: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<WindForecastRecord> fetchWindByType(String forecastType) {
        try {
            String url = baseUrl + "/dataset/Forecasts_5Min"
                    + "?limit=288"
                    + "&filter=" + encode("{\"ForecastType\":\"" + forecastType + "\"}");
            WindForecastResponse resp = get(url, WindForecastResponse.class);
            if (resp == null || resp.records() == null) return Collections.emptyList();
            return resp.records();
        } catch (Exception e) {
            log.warn("Wind forecast for {} failed: {}", forecastType, e.getMessage());
            return Collections.emptyList();
        }
    }

    // ── Wind Share – Declaration Production ──────────────────────────────────

    public List<DeclarationRecord> fetchWindShare(String priceArea) {
        try {
            String url = baseUrl + "/dataset/DeclarationProduction"
                    + "?limit=48"
                    + "&filter=" + encode("{\"PriceArea\":\"" + priceArea
                    + "\",\"ProductionType\":[\"WindOnshore\",\"WindOffshore\"]}");
            DeclarationResponse resp = get(url, DeclarationResponse.class);
            if (resp == null || resp.records() == null) return Collections.emptyList();
            log.info("DeclarationProduction: {} records for {}", resp.records().size(), priceArea);
            return resp.records();
        } catch (Exception e) {
            log.error("DeclarationProduction failed for {}: {}", priceArea, e.getMessage());
            return Collections.emptyList();
        }
    }

    // ── Generic GET ───────────────────────────────────────────────────────────

    private <T> T get(String url, Class<T> type) {
        return webClientBuilder.build()
                .get().uri(URI.create(url)).retrieve()
                .bodyToMono(type).block();
    }

    private static String encode(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8).replace("+", "%20");
    }

    // ── Timestamp parser ──────────────────────────────────────────────────────

    static LocalDateTime parseHour(String s) {
        if (s == null || s.isBlank()) return null;
        // Try ISO with offset
        try {
            return ZonedDateTime.parse(s, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                    .withZoneSameInstant(DK_ZONE)
                    .toLocalDateTime().withMinute(0).withSecond(0).withNano(0);
        } catch (DateTimeParseException ignored) {}
        // Try plain yyyy-MM-dd'T'HH:mm:ss (API JSON format per docs)
        try {
            return LocalDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))
                    .withMinute(0).withSecond(0).withNano(0);
        } catch (DateTimeParseException ignored) {}
        // Try yyyy-MM-dd'T'HH:mm (shorter form sometimes returned)
        try {
            return LocalDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
                    .withMinute(0).withSecond(0).withNano(0);
        } catch (DateTimeParseException ignored) {}
        log.warn("Could not parse timestamp: '{}'", s);
        return null;
    }

    // ── Record types ──────────────────────────────────────────────────────────

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DayAheadResponse(@JsonProperty("records") List<DayAheadRecord> records) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DayAheadRecord(
            // Correct field names per API docs
            @JsonProperty("TimeDK")           String timeDk,
            @JsonProperty("TimeUTC")          String timeUtc,
            @JsonProperty("PriceArea")        String priceArea,
            @JsonProperty("DayAheadPriceDKK") Double dayAheadPriceDkk) {

        public LocalDateTime parsedHour() {
            LocalDateTime dt = parseHour(timeDk != null ? timeDk : timeUtc);
            return dt;
        }
        public double priceDkkKwh() {
            return dayAheadPriceDkk != null ? dayAheadPriceDkk / 1000.0 : 0.0;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Co2Response(@JsonProperty("records") List<Co2Record> records) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Co2Record(
            @JsonProperty("Minutes5DK")  String minutes5Dk,
            @JsonProperty("Minutes5UTC") String minutes5Utc,
            @JsonProperty("CO2Emission") Double co2Emission) {
        public LocalDateTime parsedHour() {
            LocalDateTime dt = parseHour(minutes5Dk != null ? minutes5Dk : minutes5Utc);
            return dt != null ? dt : LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Co2ProgResponse(@JsonProperty("records") List<Co2ProgRecord> records) {}

    /** CO2EmisProg uses CO2Emission (same field name as CO2Emis per API docs) */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Co2ProgRecord(
            @JsonProperty("Minutes5DK")  String minutes5Dk,
            @JsonProperty("Minutes5UTC") String minutes5Utc,
            @JsonProperty("CO2Emission") Double co2Emission) {  // ← was CO2Emis, now correct
        public LocalDateTime parsedHour() {
            LocalDateTime dt = parseHour(minutes5Dk != null ? minutes5Dk : minutes5Utc);
            return dt != null ? dt : LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        }
        public Double co2Emis() { return co2Emission; }  // alias for polling service
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WindForecastResponse(@JsonProperty("records") List<WindForecastRecord> records) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WindForecastRecord(
            @JsonProperty("Minutes5DK")       String minutes5Dk,
            @JsonProperty("Minutes5UTC")      String minutes5Utc,
            @JsonProperty("ForecastType")     String forecastType,
            @JsonProperty("ForecastDayAhead") Double forecastDayAhead) {  // MW
        public LocalDateTime parsedHour() {
            LocalDateTime dt = parseHour(minutes5Dk != null ? minutes5Dk : minutes5Utc);
            return dt != null ? dt : LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        }
        public double totalWindMwh() {
            return forecastDayAhead != null ? forecastDayAhead : 0.0;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DeclarationResponse(@JsonProperty("records") List<DeclarationRecord> records) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DeclarationRecord(
            @JsonProperty("HourUTC")        String hourUtc,
            @JsonProperty("HourDK")         String hourDk,
            @JsonProperty("PriceArea")      String priceArea,
            @JsonProperty("ProductionType") String productionType,
            @JsonProperty("ShareTotal")     Double shareTotal) {
        public LocalDateTime parsedHour() {
            LocalDateTime dt = parseHour(hourDk != null ? hourDk : hourUtc);
            return dt != null ? dt : LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        }
    }
}
