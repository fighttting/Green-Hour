package dk.greenhour.repository;

import dk.greenhour.domain.device.DeviceGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceGroupRepository extends JpaRepository<DeviceGroup, Long> {
    List<DeviceGroup> findByUserId(Long userId);
}
