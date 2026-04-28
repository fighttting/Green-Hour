package dk.greenhour.dto.energy;

import dk.greenhour.domain.user.EnergyZone;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public class EnergySnapshotDTO {

    @Schema(description = "One hourly energy data point")
    public record Response(
            LocalDateTime hour,
            EnergyZone energyZone,

            @Schema(description = "Spot price in DKK/kWh (excl. taxes)")
            Double spotPriceDkkKwh,

            @Schema(description = "CO₂ intensity in gCO₂/kWh")
            Double co2IntensityGKwh,

            @Schema(description = "Wind share of total production (0.0–1.0)")
            Double windShareFraction,

            @Schema(description = "Forecasted wind speed in m/s")
            Double forecastWindSpeedMs,

            @Schema(description = "Colour category for chart rendering")
            TrafficLight trafficLight,

            boolean isForecast,
            LocalDateTime fetchedAt
    ) {}

    /**
     * Colour category used for the green/yellow/red chart.
     * Computed by EnergySnapshotMapper based on price + CO₂ combined score.
     */
    public enum TrafficLight {
        GREEN,   // cheap AND clean
        YELLOW,  // one dimension good
        RED      // expensive OR dirty
    }
}
