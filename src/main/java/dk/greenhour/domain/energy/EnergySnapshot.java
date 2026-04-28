package dk.greenhour.domain.energy;

import dk.greenhour.domain.user.EnergyZone;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Stores a single hourly snapshot of energy market data polled from external APIs.
 * This is the raw data layer used by the forecasting engine.
 *
 * Sources:
 *   - Spot price: EnergiDataService (Energinet)
 *   - CO₂ intensity: CO2Signal or EnergiDataService
 *   - Wind share: EnergiDataService production mix
 *   - Wind forecast: DMI weather API
 */
@Entity
@Table(
    name = "energy_snapshot",
    uniqueConstraints = @UniqueConstraint(columnNames = {"hour", "energy_zone"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnergySnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The hour this snapshot applies to (truncated to the start of the hour) */
    @Column(nullable = false)
    private LocalDateTime hour;

    @Enumerated(EnumType.STRING)
    @Column(name = "energy_zone", nullable = false)
    private EnergyZone energyZone;

    /** Spot price in DKK/kWh (ex. taxes) */
    private Double spotPriceDkkKwh;

    /** CO₂ intensity in gCO₂/kWh */
    private Double co2IntensityGKwh;

    /** Share of wind in total production (0.0 – 1.0) */
    private Double windShareFraction;

    /** Forecasted wind speed at hub height (m/s) – from DMI */
    private Double forecastWindSpeedMs;

    /** Whether this snapshot is a forecast (true) or an actuals value (false) */
    @Column(nullable = false)
    @Builder.Default
    private Boolean isForecast = false;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime fetchedAt = LocalDateTime.now();
}
