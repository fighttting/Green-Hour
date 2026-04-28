package dk.greenhour.mapper;

import dk.greenhour.domain.recommendation.Recommendation;
import dk.greenhour.dto.recommendation.RecommendationDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RecommendationMapper {

    @Mapping(target = "deviceId",   source = "device.id")
    @Mapping(target = "deviceName", source = "device.name")
    RecommendationDTO.Response toResponse(Recommendation recommendation);
}
