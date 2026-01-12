package org.devdaniel.clone.repository;

import org.devdaniel.clone.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ProfileRepository extends JpaRepository<Profile, UUID> {
    Optional<Profile> findByName(String name);

    @Query("SELECT SUM(p.credit) FROM Profile p")
    Long sumTotalCredits();
}