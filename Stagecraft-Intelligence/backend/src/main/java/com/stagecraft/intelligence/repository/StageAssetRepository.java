package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.StageAsset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StageAssetRepository extends JpaRepository<StageAsset, UUID> {
    List<StageAsset> findByLayoutId(UUID layoutId);

    void deleteByLayoutId(UUID layoutId);

    long countByLayoutId(UUID layoutId);
}
