package dk.greenhour.controller;

import dk.greenhour.dto.recommendation.RecommendationDTO;
import dk.greenhour.mapper.RecommendationMapper;
import dk.greenhour.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Recommendations", description = "Optimal device start-time recommendations")
@RestController
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final RecommendationMapper recommendationMapper;

    @Operation(summary = "Generate a new recommendation for a device")
    @PostMapping("/api/devices/{deviceId}/recommendations")
    public ResponseEntity<RecommendationDTO.Response> generate(@PathVariable Long deviceId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recommendationMapper.toResponse(
                        recommendationService.generateRecommendation(deviceId)));
    }

    @Operation(summary = "Get all recommendations for a user")
    @GetMapping("/api/users/{userId}/recommendations")
    public ResponseEntity<List<RecommendationDTO.Response>> getForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(
                recommendationService.getRecommendationsForUser(userId).stream()
                        .map(recommendationMapper::toResponse).toList());
    }

    @Operation(summary = "Get recommendations for a specific device")
    @GetMapping("/api/devices/{deviceId}/recommendations")
    public ResponseEntity<List<RecommendationDTO.Response>> getForDevice(@PathVariable Long deviceId) {
        return ResponseEntity.ok(
                recommendationService.getRecommendationsForDevice(deviceId).stream()
                        .map(recommendationMapper::toResponse).toList());
    }

    @Operation(summary = "Override a recommendation with a manually chosen start time")
    @PatchMapping("/api/recommendations/{id}/override")
    public ResponseEntity<RecommendationDTO.Response> override(
            @PathVariable Long id,
            @Valid @RequestBody RecommendationDTO.OverrideRequest request) {
        return ResponseEntity.ok(
                recommendationMapper.toResponse(
                        recommendationService.applyManualOverride(id, request.chosenStartTime())));
    }
}
