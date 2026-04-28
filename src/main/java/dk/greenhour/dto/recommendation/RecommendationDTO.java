package dk.greenhour.dto.recommendation;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class RecommendationDTO {

    public record Response(
            Long id,
            Long deviceId,
            String deviceName,

            LocalDateTime recommendedStartTime,

            @Schema(description = "Estimated cost at recommended time (DKK)")
            Double estimatedCostDkk,

            @Schema(description = "Estimated CO₂ at recommended time (grams)")
            Double estimatedCo2Grams,

            @Schema(description = "Cost if run immediately (DKK)")
            Double baselineCostDkk,

            @Schema(description = "CO₂ if run immediately (grams)")
            Double baselineCo2Grams,

            @Schema(description = "Money saved vs running immediately (DKK)")
            Double costSavingDkk,

            @Schema(description = "CO₂ saved vs running immediately (grams)")
            Double co2SavingGrams,

            boolean manualOverride,
            LocalDateTime overrideStartTime,
            boolean notificationSent,
            LocalDateTime createdAt
    ) {}

    public record OverrideRequest(
            @NotNull
            LocalDateTime chosenStartTime
    ) {}
}
