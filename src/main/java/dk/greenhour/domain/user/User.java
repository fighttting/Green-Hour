package dk.greenhour.domain.user;

import dk.greenhour.domain.device.Device;
import dk.greenhour.domain.device.DeviceGroup;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a registered Green Hour user.
 * Covers user stories: account creation, login, profile management,
 * energy zone selection, provider selection, account deletion.
 */
@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    private String firstName;
    private String lastName;

    /** DK1 or DK2 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnergyZone energyZone;

    private String electricityProvider;

    /** Latitude of home location */
    private Double homeLatitude;

    /** Longitude of home location */
    private Double homeLongitude;

    /**
     * User preference: COST_SAVING or ECO_FRIENDLY.
     * Drives how recommendations are ranked.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PreferenceMode preferenceMode = PreferenceMode.COST_SAVING;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Device> devices = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DeviceGroup> deviceGroups = new ArrayList<>();

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
