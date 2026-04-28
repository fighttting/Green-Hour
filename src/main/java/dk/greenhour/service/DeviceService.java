package dk.greenhour.service;

import dk.greenhour.domain.device.Device;
import dk.greenhour.domain.device.DeviceGroup;
import dk.greenhour.domain.user.User;
import dk.greenhour.repository.DeviceGroupRepository;
import dk.greenhour.repository.DeviceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceGroupRepository deviceGroupRepository;
    private final UserService userService;

    public Device registerDevice(Long userId, Device device) {
        User user = userService.getById(userId);
        device.setUser(user);
        return deviceRepository.save(device);
    }

    public Device save(Device device) {
        return deviceRepository.save(device);
    }

    @Transactional(readOnly = true)
    public Device getDeviceById(Long deviceId) {
        return deviceRepository.findById(deviceId)
                .orElseThrow(() -> new EntityNotFoundException("Device not found: " + deviceId));
    }

    @Transactional(readOnly = true)
    public List<Device> getDevicesForUser(Long userId) {
        return deviceRepository.findByUserId(userId);
    }

    public void deleteDevice(Long deviceId) {
        deviceRepository.delete(getDeviceById(deviceId));
    }

    public Device assignToGroup(Long deviceId, Long groupId) {
        Device device = getDeviceById(deviceId);
        device.setDeviceGroup(getGroupById(groupId));
        return deviceRepository.save(device);
    }

    public Device removeFromGroup(Long deviceId) {
        Device device = getDeviceById(deviceId);
        device.setDeviceGroup(null);
        return deviceRepository.save(device);
    }

    public DeviceGroup createGroup(Long userId, DeviceGroup group) {
        group.setUser(userService.getById(userId));
        return deviceGroupRepository.save(group);
    }

    public DeviceGroup saveGroup(DeviceGroup group) {
        return deviceGroupRepository.save(group);
    }

    @Transactional(readOnly = true)
    public DeviceGroup getGroupById(Long groupId) {
        return deviceGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("DeviceGroup not found: " + groupId));
    }

    @Transactional(readOnly = true)
    public List<DeviceGroup> getGroupsForUser(Long userId) {
        return deviceGroupRepository.findByUserId(userId);
    }

    public void deleteGroup(Long groupId) {
        DeviceGroup group = getGroupById(groupId);
        group.getDevices().forEach(d -> d.setDeviceGroup(null));
        deviceGroupRepository.delete(group);
    }

    @Transactional(readOnly = true)
    public double getGroupTotalEstimatedKwh(Long groupId) {
        return getGroupById(groupId).getDevices().stream()
                .filter(d -> d.getEstimatedEnergyKwh() != null)
                .mapToDouble(Device::getEstimatedEnergyKwh)
                .sum();
    }
}
