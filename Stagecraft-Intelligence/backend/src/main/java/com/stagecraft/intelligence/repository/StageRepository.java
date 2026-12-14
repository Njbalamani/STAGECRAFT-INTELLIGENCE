package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.Stage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StageRepository extends JpaRepository<Stage, UUID> {
    List<Stage> findByVenueIdOrderByNameAsc(UUID venueId);

    long countByVenueId(UUID venueId);
}
