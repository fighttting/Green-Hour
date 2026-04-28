package dk.greenhour.domain.notification;

import dk.greenhour.domain.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Stores a user's notification preferences.
 * Covers user stories: green hour notifications, price/CO₂ spike alerts,
 * customisable notification thresholds.
 */
@Entity
@Table(name = "notification_setting")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /** Notify when a recommended green window opens for a device */
    @Column(nullable = false)
    @Builder.Default
    private Boolean notifyOnGreenWindow = true;

    /** Notify when spot price drops below this threshold (DKK/kWh). Null = disabled */
    private Double priceDropThresholdDkk;

    /** Notify when spot price spikes above this threshold (DKK/kWh). Null = disabled */
    private Double priceSpikeThresholdDkk;

    /** Notify when CO₂ intensity drops below this threshold (gCO₂/kWh). Null = disabled */
    private Double co2DropThresholdGKwh;

    /** Notify when CO₂ intensity spikes above this threshold (gCO₂/kWh). Null = disabled */
    private Double co2SpikeThresholdGKwh;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
