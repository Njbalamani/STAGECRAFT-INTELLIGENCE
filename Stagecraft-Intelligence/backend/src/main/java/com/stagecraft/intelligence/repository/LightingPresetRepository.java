package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.LightingPreset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LightingPresetRepository extends JpaRepository<LightingPreset, UUID> {
    List<LightingPreset> findByStageIdOrderByNameAsc(UUID stageId);
}
