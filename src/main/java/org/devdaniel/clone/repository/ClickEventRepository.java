package org.devdaniel.clone.repository;

import org.devdaniel.clone.entity.ClickEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public interface ClickEventRepository extends JpaRepository<ClickEvent, UUID> {

    List<ClickEvent> findAllByOrderByClickedAtDesc();

    List<ClickEvent> findByUsernameOrderByClickedAtDesc(String username);

    List<ClickEvent> findByPageOrderByClickedAtDesc(String page);

    @Query("SELECT ce.buttonName as buttonName, COUNT(ce) as count FROM ClickEvent ce GROUP BY ce.buttonName ORDER BY count DESC")
    List<Map<String, Object>> countClicksByButton();

    @Query("SELECT ce.page as page, COUNT(ce) as count FROM ClickEvent ce GROUP BY ce.page ORDER BY count DESC")
    List<Map<String, Object>> countClicksByPage();

    @Query("SELECT ce FROM ClickEvent ce WHERE ce.clickedAt >= :startDate ORDER BY ce.clickedAt DESC")
    List<ClickEvent> findRecentClicks(LocalDateTime startDate);

    Long countByClickedAtAfter(LocalDateTime date);

    @Modifying
    @Query("DELETE FROM ClickEvent ce WHERE ce.clickedAt < :cutoffDate")
    void deleteClicksOlderThan(LocalDateTime cutoffDate);
}
