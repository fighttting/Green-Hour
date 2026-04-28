package dk.greenhour.controller;

import dk.greenhour.domain.user.EnergyZone;
import dk.greenhour.dto.energy.EnergySnapshotDTO;
import dk.greenhour.mapper.EnergySnapshotMapper;
import dk.greenhour.service.EnergyDataPollingService;
import dk.greenhour.service.EnergyDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Tag(name = "Energy Data", description = "Real-time and forecast electricity price and CO2 data")
@RestController
@RequestMapping("/api/energy")
@RequiredArgsConstructor
public class EnergyController {

    private final EnergyDataService energyDataService;
    private final EnergyDataPollingService pollingService;
    private final EnergySnapshotMapper snapshotMapper;

    @Operation(summary = "Get 24-48h forecast (cheapest and cleanest hours)")
    @GetMapping("/forecast")
    public ResponseEntity<List<EnergySnapshotDTO.Response>> getForecast(
            @RequestParam EnergyZone zone) {
        return ResponseEntity.ok(
                snapshotMapper.toResponseList(energyDataService.getForecast(zone)));
    }

    @Operation(summary = "Get historical snapshots for a time range")
    @GetMapping("/history")
    public ResponseEntity<List<EnergySnapshotDTO.Response>> getHistory(
            @RequestParam EnergyZone zone,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(
                snapshotMapper.toResponseList(energyDataService.getHistoricalRange(zone, from, to)));
    }

    @Operation(summary = "Get current hour's snapshot (real-time price and CO2)")
    @GetMapping("/current")
    public ResponseEntity<EnergySnapshotDTO.Response> getCurrent(
            @RequestParam EnergyZone zone) {
        LocalDateTime currentHour = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS);
        return ResponseEntity.ok(
                snapshotMapper.toResponse(energyDataService.getSnapshotForHour(currentHour, zone)));
    }

    @Operation(summary = "Manually trigger an API data poll (dev/admin use)")
    @PostMapping("/poll")
    public ResponseEntity<String> triggerPoll() {
        pollingService.triggerManualPoll();
        return ResponseEntity.ok("Poll triggered successfully.");
    }
}
