package dk.greenhour.dto.user;

import dk.greenhour.domain.user.EnergyZone;
import dk.greenhour.domain.user.PreferenceMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class UserDTO {

    @Schema(description = "Create a new user account")
    public record CreateRequest(
            @NotBlank @Email
            @Schema(description = "User's email address", example = "hans@example.dk")
            String email,

            @NotBlank
            @Schema(description = "Password (will be hashed server-side)", example = "s3cr3t!")
            String password,

            String firstName,
            String lastName,

            @NotNull
            @Schema(description = "Danish energy zone", example = "DK1")
            EnergyZone energyZone,

            String electricityProvider,
            Double homeLatitude,
            Double homeLongitude,

            @Schema(description = "Optimisation preference", example = "COST_SAVING")
            PreferenceMode preferenceMode
    ) {}

    @Schema(description = "Update profile fields (all optional – only supplied fields are changed)")
    public record UpdateRequest(
            String firstName,
            String lastName,
            EnergyZone energyZone,
            String electricityProvider,
            Double homeLatitude,
            Double homeLongitude,
            PreferenceMode preferenceMode
    ) {}

    @Schema(description = "User profile response")
    public record Response(
            Long id,
            String email,
            String firstName,
            String lastName,
            EnergyZone energyZone,
            String electricityProvider,
            Double homeLatitude,
            Double homeLongitude,
            PreferenceMode preferenceMode,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    public record PasswordUpdateRequest(
            @NotBlank String newPassword
    ) {}
}
