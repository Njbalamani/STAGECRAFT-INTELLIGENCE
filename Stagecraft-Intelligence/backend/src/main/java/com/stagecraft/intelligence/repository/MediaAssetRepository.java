package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.MediaAsset;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MediaCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MediaAssetRepository extends JpaRepository<MediaAsset, UUID> {
    List<MediaAsset> findAllByOrderByCreatedAtDesc();

    List<MediaAsset> findByCategoryOrderByCreatedAtDesc(MediaCategory category);

    List<MediaAsset> findByEntityTypeAndEntityId(String entityType, UUID entityId);

    List<MediaAsset> findByOriginalNameContainingIgnoreCaseOrderByCreatedAtDesc(String name);
}
