package dk.greenhour.service;

import dk.greenhour.domain.energy.EnergySnapshot;
import dk.greenhour.domain.user.EnergyZone;
import dk.greenhour.repository.EnergySnapshotRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnergyDataService {

    private final EnergySnapshotRepository snapshotRepository;

    public EnergySnapshot getSnapshotForHour(LocalDateTime hour, EnergyZone zone) {
        return snapshotRepository.findByHourAndEnergyZone(hour, zone)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No snapshot for " + zone + " at " + hour));
    }

    /**
     * Returns all snapshots from the last 25 hours onwards.
     *
     * WHY 25h window instead of "future only":
     * - CO2Emis gives the last 24h of real data (historical, not future)
     * - Day-ahead prices cover the next ~12-36h (future)
     * - By using a 25h window we always have real data to display
     *   even when future forecasts are not yet available (e.g. before noon
     *   when next-day prices are published)
     *
     * This means the "forecast" chart shows today's real hourly data
     * which is perfectly useful for making scheduling decisions.
     */
    public List<EnergySnapshot> getForecast(EnergyZone zone) {
        LocalDateTime windowStart = LocalDateTime.now().minusHours(25);
        return snapshotRepository
                .findByEnergyZoneAndHourAfterOrderByHourAsc(zone, windowStart);
    }

    public List<EnergySnapshot> getHistoricalRange(EnergyZone zone,
                                                    LocalDateTime from, LocalDateTime to) {
        return snapshotRepository
                .findByEnergyZoneAndHourBetweenOrderByHourAsc(zone, from, to);
    }
}
