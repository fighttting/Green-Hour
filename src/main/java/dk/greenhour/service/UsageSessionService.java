package dk.greenhour.service;

import dk.greenhour.domain.device.Device;
import dk.greenhour.domain.device.UsageSession;
import dk.greenhour.repository.UsageSessionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for logging and querying device usage sessions.
 * Covers: log usage time frames, personalised CO₂ and cost history,
 * per-device usage overview.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UsageSessionService {

    private final UsageSessionRepository usageSessionRepository;
    private final DeviceService deviceService;

    public UsageSession logSession(Long deviceId, UsageSession session) {
        Device device = deviceService.getDeviceById(deviceId);
        session.setDevice(device);
        // If no custom kWh provided, fall back to device default
        if (session.getActualEnergyKwh() == null) {
            session.setActualEnergyKwh(device.getEstimatedEnergyKwh());
        }
        return usageSessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public UsageSession getById(Long sessionId) {
        return usageSessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("UsageSession not found: " + sessionId));
    }

    @Transactional(readOnly = true)
    public List<UsageSession> getSessionsForDevice(Long deviceId) {
        return usageSessionRepository.findByDeviceId(deviceId);
    }

    @Transactional(readOnly = true)
    public List<UsageSession> getSessionsForDeviceInRange(
            Long deviceId, LocalDateTime from, LocalDateTime to) {
        return usageSessionRepository.findByDeviceIdAndStartTimeBetween(deviceId, from, to);
    }

    @Transactional(readOnly = true)
    public List<UsageSession> getSessionsForUserInRange(
            Long userId, LocalDateTime from, LocalDateTime to) {
        return usageSessionRepository.findByUserIdAndTimeRange(userId, from, to);
    }

    public void deleteSession(Long sessionId) {
        usageSessionRepository.deleteById(sessionId);
    }
}
