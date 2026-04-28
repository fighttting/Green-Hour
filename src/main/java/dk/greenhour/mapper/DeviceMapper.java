package dk.greenhour.mapper;

import dk.greenhour.domain.device.Device;
import dk.greenhour.dto.device.DeviceDTO;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DeviceMapper {

    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "user",         ignore = true)
    @Mapping(target = "deviceGroup",  ignore = true)
    @Mapping(target = "usageSessions",ignore = true)
    @Mapping(target = "createdAt",    ignore = true)
    @Mapping(target = "updatedAt",    ignore = true)
    Device toEntity(DeviceDTO.CreateRequest dto);

    @Mapping(target = "deviceGroupId",   source = "deviceGroup.id")
    @Mapping(target = "deviceGroupName", source = "deviceGroup.name")
    DeviceDTO.Response toResponse(Device device);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "user",         ignore = true)
    @Mapping(target = "deviceGroup",  ignore = true)
    @Mapping(target = "usageSessions",ignore = true)
    @Mapping(target = "createdAt",    ignore = true)
    @Mapping(target = "updatedAt",    ignore = true)
    void applyUpdate(DeviceDTO.UpdateRequest dto, @MappingTarget Device device);
}
