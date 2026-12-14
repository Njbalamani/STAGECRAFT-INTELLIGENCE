package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.MaintenanceRecord;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MaintenanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, UUID> {
    List<MaintenanceRecord> findByEquipmentIdOrderByPerformedAtDesc(UUID equipmentId);

    List<MaintenanceRecord> findAllByOrderByPerformedAtDesc();

    long countByStatus(MaintenanceStatus status);
}
