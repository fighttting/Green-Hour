package dk.greenhour.mapper;

import dk.greenhour.domain.energy.EnergySnapshot;
import dk.greenhour.dto.energy.EnergySnapshotDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EnergySnapshotMapper {

    @Mapping(target = "trafficLight", expression = "java(computeTrafficLight(snapshot))")
    EnergySnapshotDTO.Response toResponse(EnergySnapshot snapshot);

    List<EnergySnapshotDTO.Response> toResponseList(List<EnergySnapshot> snapshots);

    /**
     * Determines the colour category for the chart:
     *
     *  GREEN  = price ≤ 0.50 DKK/kWh  AND  CO₂ ≤ 100 gCO₂/kWh
     *  YELLOW = price ≤ 1.00 DKK/kWh  OR   CO₂ ≤ 200 gCO₂/kWh
     *  RED    = anything above
     *
     * These thresholds are a reasonable starting point for Denmark and can be
     * made configurable in a later milestone.
     */
    default EnergySnapshotDTO.TrafficLight computeTrafficLight(EnergySnapshot s) {
        Double price = s.getSpotPriceDkkKwh();
        Double co2   = s.getCo2IntensityGKwh();

        if (price == null || co2 == null) {
            return EnergySnapshotDTO.TrafficLight.YELLOW; // unknown → cautious
        }

        boolean cheapAndClean = price <= 0.50 && co2 <= 100.0;
        if (cheapAndClean) return EnergySnapshotDTO.TrafficLight.GREEN;

        boolean acceptable = price <= 1.00 || co2 <= 200.0;
        if (acceptable) return EnergySnapshotDTO.TrafficLight.YELLOW;

        return EnergySnapshotDTO.TrafficLight.RED;
    }
}
