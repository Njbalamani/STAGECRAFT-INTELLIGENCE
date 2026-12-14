package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.ProductionScene;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductionSceneRepository extends JpaRepository<ProductionScene, UUID> {
    List<ProductionScene> findByTimelineIdOrderByOrderIndexAsc(UUID timelineId);

    List<ProductionScene> findByProductionIdOrderByStartOffsetSecondsAsc(UUID productionId);

    long countByTimelineId(UUID timelineId);

    void deleteByTimelineId(UUID timelineId);
}
