package dk.greenhour.controller;

import dk.greenhour.domain.device.UsageSession;
import dk.greenhour.dto.device.UsageSessionDTO;
import dk.greenhour.mapper.UsageSessionMapper;
import dk.greenhour.service.UsageSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "Usage Sessions", description = "Log and query device usage time frames")
@RestController
@RequiredArgsConstructor
public class UsageSessionController {

    private final UsageSessionService usageSessionService;
    private final UsageSessionMapper usageSessionMapper;

    @Operation(summary = "Log a device usage session")
    @PostMapping("/api/devices/{deviceId}/sessions")
    public ResponseEntity<UsageSessionDTO.Response> logSession(
            @PathVariable Long deviceId,
            @Valid @RequestBody UsageSessionDTO.CreateRequest request) {
        UsageSession session = usageSessionMapper.toEntity(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usageSessionMapper.toResponse(
                        usageSessionService.logSession(deviceId, session)));
    }

    @Operation(summary = "Get usage sessions for a device (optional time range filter)")
    @GetMapping("/api/devices/{deviceId}/sessions")
    public ResponseEntity<List<UsageSessionDTO.Response>> getSessionsForDevice(
            @PathVariable Long deviceId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        List<UsageSession> sessions = (from != null && to != null)
                ? usageSessionService.getSessionsForDeviceInRange(deviceId, from, to)
                : usageSessionService.getSessionsForDevice(deviceId);

        return ResponseEntity.ok(sessions.stream()
                .map(usageSessionMapper::toResponse).toList());
    }

    @Operation(summary = "Get all usage sessions for a user in a time range")
    @GetMapping("/api/users/{userId}/sessions")
    public ResponseEntity<List<UsageSessionDTO.Response>> getSessionsForUser(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(
                usageSessionService.getSessionsForUserInRange(userId, from, to).stream()
                        .map(usageSessionMapper::toResponse).toList());
    }

    @Operation(summary = "Delete a usage session")
    @DeleteMapping("/api/devices/{deviceId}/sessions/{sessionId}")
    public ResponseEntity<Void> deleteSession(
            @PathVariable Long deviceId, @PathVariable Long sessionId) {
        usageSessionService.deleteSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}
