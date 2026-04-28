package dk.greenhour.controller;

import dk.greenhour.domain.device.Device;
import dk.greenhour.domain.device.DeviceGroup;
import dk.greenhour.dto.device.DeviceDTO;
import dk.greenhour.dto.device.DeviceGroupDTO;
import dk.greenhour.mapper.DeviceGroupMapper;
import dk.greenhour.mapper.DeviceMapper;
import dk.greenhour.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Devices", description = "Register and manage devices and device groups")
@RestController
@RequestMapping("/api/users/{userId}")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final DeviceMapper deviceMapper;
    private final DeviceGroupMapper deviceGroupMapper;

    // ── Devices ───────────────────────────────────────────────────────────────

    @Operation(summary = "Register a new device")
    @PostMapping("/devices")
    public ResponseEntity<DeviceDTO.Response> registerDevice(
            @PathVariable Long userId,
            @Valid @RequestBody DeviceDTO.CreateRequest request) {
        Device device = deviceMapper.toEntity(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(deviceMapper.toResponse(deviceService.registerDevice(userId, device)));
    }

    @Operation(summary = "List all devices for a user")
    @GetMapping("/devices")
    public ResponseEntity<List<DeviceDTO.Response>> listDevices(@PathVariable Long userId) {
        return ResponseEntity.ok(
                deviceService.getDevicesForUser(userId).stream()
                        .map(deviceMapper::toResponse).toList());
    }

    @Operation(summary = "Get a single device")
    @GetMapping("/devices/{deviceId}")
    public ResponseEntity<DeviceDTO.Response> getDevice(
            @PathVariable Long userId, @PathVariable Long deviceId) {
        return ResponseEntity.ok(deviceMapper.toResponse(deviceService.getDeviceById(deviceId)));
    }

    @Operation(summary = "Update device (partial update)")
    @PatchMapping("/devices/{deviceId}")
    public ResponseEntity<DeviceDTO.Response> updateDevice(
            @PathVariable Long userId,
            @PathVariable Long deviceId,
            @RequestBody DeviceDTO.UpdateRequest request) {
        Device device = deviceService.getDeviceById(deviceId);
        deviceMapper.applyUpdate(request, device);
        return ResponseEntity.ok(deviceMapper.toResponse(deviceService.save(device)));
    }

    @Operation(summary = "Delete a device")
    @DeleteMapping("/devices/{deviceId}")
    public ResponseEntity<Void> deleteDevice(
            @PathVariable Long userId, @PathVariable Long deviceId) {
        deviceService.deleteDevice(deviceId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Assign device to a group")
    @PutMapping("/devices/{deviceId}/group/{groupId}")
    public ResponseEntity<DeviceDTO.Response> assignToGroup(
            @PathVariable Long userId,
            @PathVariable Long deviceId,
            @PathVariable Long groupId) {
        return ResponseEntity.ok(
                deviceMapper.toResponse(deviceService.assignToGroup(deviceId, groupId)));
    }

    @Operation(summary = "Remove device from its group")
    @DeleteMapping("/devices/{deviceId}/group")
    public ResponseEntity<DeviceDTO.Response> removeFromGroup(
            @PathVariable Long userId, @PathVariable Long deviceId) {
        return ResponseEntity.ok(
                deviceMapper.toResponse(deviceService.removeFromGroup(deviceId)));
    }

    // ── Device Groups ─────────────────────────────────────────────────────────

    @Operation(summary = "Create a device group")
    @PostMapping("/device-groups")
    public ResponseEntity<DeviceGroupDTO.Response> createGroup(
            @PathVariable Long userId,
            @Valid @RequestBody DeviceGroupDTO.CreateRequest request) {
        DeviceGroup group = deviceGroupMapper.toEntity(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(deviceGroupMapper.toResponse(deviceService.createGroup(userId, group)));
    }

    @Operation(summary = "List all device groups for a user")
    @GetMapping("/device-groups")
    public ResponseEntity<List<DeviceGroupDTO.Response>> listGroups(@PathVariable Long userId) {
        return ResponseEntity.ok(
                deviceService.getGroupsForUser(userId).stream()
                        .map(deviceGroupMapper::toResponse).toList());
    }

    @Operation(summary = "Get a device group (includes total kWh)")
    @GetMapping("/device-groups/{groupId}")
    public ResponseEntity<DeviceGroupDTO.Response> getGroup(
            @PathVariable Long userId, @PathVariable Long groupId) {
        return ResponseEntity.ok(
                deviceGroupMapper.toResponse(deviceService.getGroupById(groupId)));
    }

    @Operation(summary = "Update device group name")
    @PatchMapping("/device-groups/{groupId}")
    public ResponseEntity<DeviceGroupDTO.Response> updateGroup(
            @PathVariable Long userId,
            @PathVariable Long groupId,
            @RequestBody DeviceGroupDTO.UpdateRequest request) {
        DeviceGroup group = deviceService.getGroupById(groupId);
        if (request.name() != null) group.setName(request.name());
        return ResponseEntity.ok(
                deviceGroupMapper.toResponse(deviceService.saveGroup(group)));
    }

    @Operation(summary = "Delete a device group (devices are unlinked, not deleted)")
    @DeleteMapping("/device-groups/{groupId}")
    public ResponseEntity<Void> deleteGroup(
            @PathVariable Long userId, @PathVariable Long groupId) {
        deviceService.deleteGroup(groupId);
        return ResponseEntity.noContent().build();
    }
}
