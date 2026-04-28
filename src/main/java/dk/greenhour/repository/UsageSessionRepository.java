package dk.greenhour.repository;

import dk.greenhour.domain.device.UsageSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface UsageSessionRepository extends JpaRepository<UsageSession, Long> {

    List<UsageSession> findByDeviceId(Long deviceId);

    List<UsageSession> findByDeviceIdAndStartTimeBetween(
            Long deviceId, LocalDateTime from, LocalDateTime to);

    @Query("SELECT s FROM UsageSession s WHERE s.device.user.id = :userId " +
           "AND s.startTime BETWEEN :from AND :to")
    List<UsageSession> findByUserIdAndTimeRange(
            @Param("userId") Long userId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
}
