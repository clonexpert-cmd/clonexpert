package org.devdaniel.clone.repository;

import org.devdaniel.clone.entity.PageTimeEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public interface PageTimeEventRepository extends JpaRepository<PageTimeEvent, UUID> {

    List<PageTimeEvent> findAllByOrderByRecordedAtDesc();

    List<PageTimeEvent> findByUsernameOrderByRecordedAtDesc(String username);

    List<PageTimeEvent> findByPageOrderByRecordedAtDesc(String page);

    @Query("SELECT pe.page as page, AVG(pe.timeSpent) as avgTime, COUNT(pe) as count FROM PageTimeEvent pe GROUP BY pe.page ORDER BY avgTime DESC")
    List<Map<String, Object>> getAverageTimeByPage();

    @Query("SELECT pe.username as username, SUM(pe.timeSpent) as totalTime FROM PageTimeEvent pe WHERE pe.username IS NOT NULL GROUP BY pe.username ORDER BY totalTime DESC")
    List<Map<String, Object>> getTotalTimeByUser();

    @Query("SELECT pe FROM PageTimeEvent pe WHERE pe.recordedAt >= :startDate ORDER BY pe.recordedAt DESC")
    List<PageTimeEvent> findRecentPageTimes(LocalDateTime startDate);

    @Query("SELECT AVG(pe.timeSpent) FROM PageTimeEvent pe WHERE pe.page = :page")
    Double getAverageTimeForPage(String page);

    @Modifying
    @Query("DELETE FROM PageTimeEvent pe WHERE pe.recordedAt < :cutoffDate")
    void deletePageTimesOlderThan(LocalDateTime cutoffDate);
}
