package dk.greenhour.dto.device;

import dk.greenhour.domain.device.DeviceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class DeviceDTO {

    @Schema(description = "Register a new device")
    public record CreateRequest(
            @NotBlank
            @Schema(example = "Upstairs Washing Machine")
            String name,

            @NotNull
            DeviceType type,

            @Schema(description = "Estimated energy per use in kWh", example = "0.9")
            Double estimatedEnergyKwh,

            @Schema(description = "Estimated run duration in minutes", example = "60")
            Integer estimatedDurationMinutes,

            @Schema(description = "Earliest acceptable start time", example = "18:00")
            LocalTime flexWindowStart,

            @Schema(description = "Latest acceptable end time", example = "23:00")
            LocalTime flexWindowEnd,

            Long deviceGroupId
    ) {}

    public record UpdateRequest(
            String name,
            DeviceType type,
            Double estimatedEnergyKwh,
            Integer estimatedDurationMinutes,
            LocalTime flexWindowStart,
            LocalTime flexWindowEnd,
            Long deviceGroupId
    ) {}

    public record Response(
            Long id,
            String name,
            DeviceType type,
            Double estimatedEnergyKwh,
            Integer estimatedDurationMinutes,
            LocalTime flexWindowStart,
            LocalTime flexWindowEnd,
            Long deviceGroupId,
            String deviceGroupName,
            LocalDateTime createdAt
    ) {}
}
