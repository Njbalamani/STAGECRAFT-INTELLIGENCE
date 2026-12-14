package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.LightingFixture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LightingFixtureRepository extends JpaRepository<LightingFixture, UUID> {
    List<LightingFixture> findByStageIdOrderByNameAsc(UUID stageId);

    long countByStageId(UUID stageId);

    long countByActiveTrue();
}
