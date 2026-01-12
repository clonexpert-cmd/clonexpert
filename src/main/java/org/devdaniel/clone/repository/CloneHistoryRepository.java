package org.devdaniel.clone.repository;

import org.devdaniel.clone.entity.CloneHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface CloneHistoryRepository extends JpaRepository<CloneHistory, UUID> {

    List<CloneHistory> findByProfileIdOrderByCreatedAtDesc(UUID profileId);

    List<CloneHistory> findAllByOrderByCreatedAtDesc();

    @Query("SELECT COUNT(c) FROM CloneHistory c")
    Long countTotal();
}
