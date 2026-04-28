package dk.greenhour.repository;

import dk.greenhour.domain.recommendation.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    @Query("SELECT r FROM Recommendation r JOIN FETCH r.device d JOIN FETCH d.user " +
           "WHERE d.user.id = :userId ORDER BY r.recommendedStartTime ASC")
    List<Recommendation> findByDeviceUserIdOrderByRecommendedStartTimeAsc(
            @Param("userId") Long userId);

    @Query("SELECT r FROM Recommendation r JOIN FETCH r.device " +
           "WHERE r.device.id = :deviceId")
    List<Recommendation> findByDeviceId(@Param("deviceId") Long deviceId);

    /** Used by override — needs JOIN FETCH so device.name is accessible after session */
    @Query("SELECT r FROM Recommendation r JOIN FETCH r.device d JOIN FETCH d.user " +
           "WHERE r.id = :id")
    Optional<Recommendation> findByIdWithDevice(@Param("id") Long id);

    List<Recommendation> findByNotificationSentFalseAndRecommendedStartTimeBefore(
            LocalDateTime threshold);
}
