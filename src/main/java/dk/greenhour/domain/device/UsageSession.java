package dk.greenhour.domain.device;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Records a specific time window during which the user ran a device.
 * Covers user stories: logging device usage sessions, tracking CO₂ footprint,
 * tracking energy cost composition, personalised historical data.
 */
@Entity
@Table(name = "usage_session")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsageSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    /**
     * Actual or user-estimated energy consumed in this session (kWh).
     * May be overridden by the user from the device's default.
     */
    private Double actualEnergyKwh;

    /**
     * Estimated cost for this session in DKK,
     * computed at log-time from historical price data.
     */
    private Double estimatedCostDkk;

    /**
     * Estimated CO₂ emissions for this session in grams,
     * computed at log-time from carbon intensity data.
     */
    private Double estimatedCo2Grams;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
