package dk.greenhour.repository;

import dk.greenhour.domain.energy.EnergySnapshot;
import dk.greenhour.domain.user.EnergyZone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EnergySnapshotRepository extends JpaRepository<EnergySnapshot, Long> {

    Optional<EnergySnapshot> findByHourAndEnergyZone(LocalDateTime hour, EnergyZone zone);

    List<EnergySnapshot> findByEnergyZoneAndHourBetweenOrderByHourAsc(
            EnergyZone zone, LocalDateTime from, LocalDateTime to);

    /** All future snapshots regardless of isForecast flag */
    List<EnergySnapshot> findByEnergyZoneAndHourAfterOrderByHourAsc(
            EnergyZone zone, LocalDateTime after);

    /** Legacy – kept for backward compat */
    List<EnergySnapshot> findByEnergyZoneAndHourAfterAndIsForecastTrueOrderByHourAsc(
            EnergyZone zone, LocalDateTime after);
}
