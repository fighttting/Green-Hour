package dk.greenhour.dto.device;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class UsageSessionDTO {

    public record CreateRequest(
            @NotNull
            @Schema(description = "When the device started", example = "2024-03-15T20:00:00")
            LocalDateTime startTime,

            @NotNull
            @Schema(description = "When the device finished", example = "2024-03-15T21:00:00")
            LocalDateTime endTime,

            @Schema(description = "Override kWh for this session (uses device default if null)")
            Double actualEnergyKwh
    ) {}

    public record Response(
            Long id,
            Long deviceId,
            String deviceName,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Double actualEnergyKwh,
            Double estimatedCostDkk,
            Double estimatedCo2Grams,
            LocalDateTime createdAt
    ) {}
}
