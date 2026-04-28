package dk.greenhour.repository;

import dk.greenhour.domain.device.Device;
import dk.greenhour.domain.device.DeviceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> findByUserId(Long userId);
    List<Device> findByUserIdAndType(Long userId, DeviceType type);
    List<Device> findByDeviceGroupId(Long groupId);
}
