package dk.greenhour.service;

import dk.greenhour.domain.device.Device;
import dk.greenhour.domain.energy.EnergySnapshot;
import dk.greenhour.domain.recommendation.Recommendation;
import dk.greenhour.domain.user.PreferenceMode;
import dk.greenhour.repository.RecommendationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final DeviceService deviceService;
    private final EnergyDataService energyDataService;

    public Recommendation generateRecommendation(Long deviceId) {
        Device device = deviceService.getDeviceById(deviceId);

        // Get all future snapshots (includes day-ahead prices + CO2 prognosis)
        List<EnergySnapshot> candidates = energyDataService
                .getForecast(device.getUser().getEnergyZone());

        if (candidates.isEmpty()) {
            throw new IllegalStateException(
                "No energy forecast data available. Please trigger a data poll first " +
                "(POST /api/energy/poll), then try again.");
        }

        // Apply flex window filter if set
        List<EnergySnapshot> filtered = applyFlexWindow(candidates, device);
        if (filtered.isEmpty()) filtered = candidates; // fall back to all if window yields nothing

        PreferenceMode mode = device.getUser().getPreferenceMode();
        EnergySnapshot best = pickBest(filtered, mode);

        // Baseline: the first available snapshot (closest to now)
        EnergySnapshot baseline = candidates.get(0);

        double kwh = device.getEstimatedEnergyKwh() != null ? device.getEstimatedEnergyKwh() : 1.0;

        Recommendation rec = Recommendation.builder()
                .device(device)
                .recommendedStartTime(best.getHour())
                .estimatedCostDkk(safeMultiply(best.getSpotPriceDkkKwh(), kwh))
                .estimatedCo2Grams(safeMultiply(best.getCo2IntensityGKwh(), kwh))
                .baselineCostDkk(safeMultiply(baseline.getSpotPriceDkkKwh(), kwh))
                .baselineCo2Grams(safeMultiply(baseline.getCo2IntensityGKwh(), kwh))
                .costSavingDkk(safeMultiply(baseline.getSpotPriceDkkKwh(), kwh)
                             - safeMultiply(best.getSpotPriceDkkKwh(), kwh))
                .co2SavingGrams(safeMultiply(baseline.getCo2IntensityGKwh(), kwh)
                              - safeMultiply(best.getCo2IntensityGKwh(), kwh))
                .build();

        return recommendationRepository.save(rec);
    }

    @Transactional(readOnly = true)
    public List<Recommendation> getRecommendationsForUser(Long userId) {
        return recommendationRepository.findByDeviceUserIdOrderByRecommendedStartTimeAsc(userId);
    }

    @Transactional(readOnly = true)
    public List<Recommendation> getRecommendationsForDevice(Long deviceId) {
        return recommendationRepository.findByDeviceId(deviceId);
    }

    public Recommendation applyManualOverride(Long id, LocalDateTime chosenTime) {
        Recommendation rec = recommendationRepository.findByIdWithDevice(id)
                .orElseThrow(() -> new EntityNotFoundException("Recommendation not found: " + id));
        rec.setManualOverride(true);
        rec.setOverrideStartTime(chosenTime);
        return recommendationRepository.save(rec);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private List<EnergySnapshot> applyFlexWindow(List<EnergySnapshot> snapshots, Device device) {
        LocalTime start = device.getFlexWindowStart();
        LocalTime end   = device.getFlexWindowEnd();
        if (start == null || end == null) return snapshots;
        return snapshots.stream()
                .filter(s -> {
                    LocalTime h = s.getHour().toLocalTime();
                    return !h.isBefore(start) && !h.isAfter(end);
                })
                .collect(Collectors.toList());
    }

    private EnergySnapshot pickBest(List<EnergySnapshot> candidates, PreferenceMode mode) {
        Comparator<EnergySnapshot> cmp = switch (mode) {
            case ECO_FRIENDLY -> Comparator.comparingDouble(
                    s -> s.getCo2IntensityGKwh() != null ? s.getCo2IntensityGKwh() : Double.MAX_VALUE);
            default -> Comparator.comparingDouble(
                    s -> s.getSpotPriceDkkKwh() != null ? s.getSpotPriceDkkKwh() : Double.MAX_VALUE);
        };
        return candidates.stream().min(cmp)
                .orElseThrow(() -> new IllegalStateException("No candidate slots available"));
    }

    private double safeMultiply(Double a, double b) {
        return a != null ? a * b : 0.0;
    }
}
