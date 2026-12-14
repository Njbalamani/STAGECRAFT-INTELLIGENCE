package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.StageLayout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StageLayoutRepository extends JpaRepository<StageLayout, UUID> {
    List<StageLayout> findByStageIdOrderByRevisionDesc(UUID stageId);

    List<StageLayout> findByStageIdAndCurrentTrue(UUID stageId);

    Optional<StageLayout> findFirstByStageIdOrderByRevisionDesc(UUID stageId);

    long countByStageId(UUID stageId);
}
