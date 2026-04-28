package dk.greenhour.mapper;

import dk.greenhour.domain.device.Device;
import dk.greenhour.domain.device.DeviceGroup;
import dk.greenhour.dto.device.DeviceGroupDTO;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(componentModel = "spring", uses = {DeviceMapper.class})
public abstract class DeviceGroupMapper {

    @Autowired
    protected DeviceMapper deviceMapper;

    @Mapping(target = "id",        ignore = true)
    @Mapping(target = "user",      ignore = true)
    @Mapping(target = "devices",   ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    public abstract DeviceGroup toEntity(DeviceGroupDTO.CreateRequest dto);

    @Mapping(target = "devices",           expression = "java(mapDevices(group))")
    @Mapping(target = "totalEstimatedKwh", expression = "java(sumKwh(group))")
    public abstract DeviceGroupDTO.Response toResponse(DeviceGroup group);

    protected List<dk.greenhour.dto.device.DeviceDTO.Response> mapDevices(DeviceGroup group) {
        return group.getDevices().stream()
                .map(deviceMapper::toResponse)
                .toList();
    }

    protected double sumKwh(DeviceGroup group) {
        return group.getDevices().stream()
                .filter(d -> d.getEstimatedEnergyKwh() != null)
                .mapToDouble(Device::getEstimatedEnergyKwh)
                .sum();
    }
}
