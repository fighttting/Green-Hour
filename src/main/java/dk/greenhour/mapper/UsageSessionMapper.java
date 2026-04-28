package dk.greenhour.mapper;

import dk.greenhour.domain.device.UsageSession;
import dk.greenhour.dto.device.UsageSessionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UsageSessionMapper {

    @Mapping(target = "id",              ignore = true)
    @Mapping(target = "device",          ignore = true)
    @Mapping(target = "estimatedCostDkk",  ignore = true)
    @Mapping(target = "estimatedCo2Grams", ignore = true)
    @Mapping(target = "createdAt",       ignore = true)
    UsageSession toEntity(UsageSessionDTO.CreateRequest dto);

    @Mapping(target = "deviceId",   source = "device.id")
    @Mapping(target = "deviceName", source = "device.name")
    UsageSessionDTO.Response toResponse(UsageSession session);
}
