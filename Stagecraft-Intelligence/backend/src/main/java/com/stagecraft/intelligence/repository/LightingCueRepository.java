package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.LightingCue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LightingCueRepository extends JpaRepository<LightingCue, UUID> {
    List<LightingCue> findByProductionIdOrderByCueNumberAsc(UUID productionId);

    List<LightingCue> findBySceneIdOrderByCueNumberAsc(UUID sceneId);

    long countByApprovedFalse();

    long countByProductionId(UUID productionId);
}
