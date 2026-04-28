package dk.greenhour.dto.device;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

public class DeviceGroupDTO {

    public record CreateRequest(
            @NotBlank
            @Schema(example = "Kitchen")
            String name
    ) {}

    public record UpdateRequest(String name) {}

    public record Response(
            Long id,
            String name,
            List<DeviceDTO.Response> devices,
            Double totalEstimatedKwh,
            LocalDateTime createdAt
    ) {}
}
