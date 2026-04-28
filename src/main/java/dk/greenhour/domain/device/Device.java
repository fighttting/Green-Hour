package dk.greenhour.domain.device;

import dk.greenhour.domain.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A household device registered by a user (e.g. washing machine, EV charger).
 * Covers user stories: device registration, custom name, device type,
 * flexibility window, energy consumption, device deletion.
 */
@Entity
@Table(name = "device")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_group_id")
    private DeviceGroup deviceGroup;

    /** User-defined display name (e.g. "Upstairs Washing Machine") */
    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceType type;

    /**
     * Estimated energy consumption per single use in kWh.
     * Used for cost and CO₂ calculations.
     */
    private Double estimatedEnergyKwh;

    /**
     * Estimated duration of a single run in minutes.
     * Used together with the flexibility window to find optimal slots.
     */
    private Integer estimatedDurationMinutes;

    // ── Flexibility window ──────────────────────────────────────────────────
    /** Earliest time the user is willing to start the device (e.g. 18:00) */
    private LocalTime flexWindowStart;

    /** Latest time by which the device must finish (e.g. 23:00) */
    private LocalTime flexWindowEnd;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    /** Historical usage sessions logged by the user */
    @OneToMany(mappedBy = "device", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<UsageSession> usageSessions = new ArrayList<>();

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
