package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.ProductionTimeline;
import com.stagecraft.intelligence.domain.enums.DomainEnums.TimelineStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductionTimelineRepository extends JpaRepository<ProductionTimeline, UUID> {
    List<ProductionTimeline> findByProductionIdOrderByRevisionDesc(UUID productionId);

    Optional<ProductionTimeline> findFirstByProductionIdOrderByRevisionDesc(UUID productionId);

    List<ProductionTimeline> findByStatusOrderByCreatedAtDesc(TimelineStatus status);
}
