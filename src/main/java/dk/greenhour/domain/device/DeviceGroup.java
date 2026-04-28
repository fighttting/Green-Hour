package dk.greenhour.domain.device;

import dk.greenhour.domain.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A named group of devices belonging to a user (e.g. "Kitchen", "EV Charging").
 * Covers user stories: device grouping, group naming, group consumption overview.
 */
@Entity
@Table(name = "device_group")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** User-defined group name (e.g. "Kitchen", "Garage") */
    @Column(nullable = false)
    private String name;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "deviceGroup")
    @Builder.Default
    private List<Device> devices = new ArrayList<>();

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
