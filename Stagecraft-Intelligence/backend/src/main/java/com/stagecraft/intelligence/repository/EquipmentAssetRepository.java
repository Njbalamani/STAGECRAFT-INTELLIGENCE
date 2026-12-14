package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.EquipmentAsset;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentCategory;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface EquipmentAssetRepository extends JpaRepository<EquipmentAsset, UUID> {
    List<EquipmentAsset> findAllByOrderByNameAsc();

    List<EquipmentAsset> findByCategoryOrderByNameAsc(EquipmentCategory category);

    List<EquipmentAsset> findByStatusOrderByNameAsc(EquipmentStatus status);

    List<EquipmentAsset> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

    long countByStatusIn(Collection<EquipmentStatus> statuses);

    long countByCategory(EquipmentCategory category);
}
