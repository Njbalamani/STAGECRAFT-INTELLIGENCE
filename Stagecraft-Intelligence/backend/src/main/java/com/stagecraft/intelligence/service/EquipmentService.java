package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.EquipmentAsset;
import com.stagecraft.intelligence.domain.entity.MaintenanceRecord;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentCategory;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MaintenanceStatus;
import com.stagecraft.intelligence.repository.EquipmentAssetRepository;
import com.stagecraft.intelligence.repository.MaintenanceRecordRepository;
import com.stagecraft.intelligence.repository.ShowProductionRepository;
import com.stagecraft.intelligence.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentAssetRepository equipmentRepository;
    private final MaintenanceRecordRepository maintenanceRepository;
    private final ShowProductionRepository productionRepository;
    private final VendorRepository vendorRepository;
    private final RealtimeEventService realtimeEventService;

    @Transactional(readOnly = true)
    public List<EquipmentAsset> list(EquipmentCategory category, EquipmentStatus status, String search) {
        if (search != null && !search.isBlank()) {
            return equipmentRepository.findByNameContainingIgnoreCaseOrderByNameAsc(search.trim());
        }
        if (category != null) {
            return equipmentRepository.findByCategoryOrderByNameAsc(category);
        }
        if (status != null) {
            return equipmentRepository.findByStatusOrderByNameAsc(status);
        }
        return equipmentRepository.findAllByOrderByNameAsc();
    }

    @Transactional
    @Audited(action = "CREATE_EQUIPMENT", entityType = "EquipmentAsset")
    public EquipmentAsset create(EquipmentAsset asset) {
        asset.setId(null);
        return equipmentRepository.save(asset);
    }

    @Transactional
    @Audited(action = "UPDATE_EQUIPMENT", entityType = "EquipmentAsset")
    public EquipmentAsset update(UUID id, EquipmentAsset payload) {
        EquipmentAsset asset = get(id);
        asset.setName(payload.getName());
        asset.setCategory(payload.getCategory());
        asset.setSerialNumber(payload.getSerialNumber());
        asset.setManufacturer(payload.getManufacturer());
        asset.setModel(payload.getModel());
        asset.setPurchaseDate(payload.getPurchaseDate());
        asset.setPurchaseCost(payload.getPurchaseCost());
        asset.setCondition(payload.getCondition());
        asset.setStatus(payload.getStatus());
        asset.setDailyRate(payload.getDailyRate());
        asset.setReplacementValue(payload.getReplacementValue());
        asset.setLocation(payload.getLocation());
        asset.setVendorId(payload.getVendorId());
        asset.setNextServiceDue(payload.getNextServiceDue());
        asset.setNotes(payload.getNotes());
        asset.setConditionNotes(payload.getConditionNotes());
        asset.setImageColor(payload.getImageColor());
        return equipmentRepository.save(asset);
    }

    @Transactional
    @Audited(action = "DELETE_EQUIPMENT", entityType = "EquipmentAsset")
    public void delete(UUID id) {
        equipmentRepository.delete(get(id));
    }

    @Transactional
    @Audited(action = "ALLOCATE_EQUIPMENT", entityType = "EquipmentAsset")
    public EquipmentAsset allocate(UUID id, UUID productionId, Instant rentalStart, Instant rentalEnd) {
        EquipmentAsset asset = get(id);
        if (asset.getStatus() == EquipmentStatus.RETIRED || asset.getStatus() == EquipmentStatus.IN_MAINTENANCE) {
            throw new DomainConflictException("Equipment is not available for allocation");
        }
        productionRepository.findById(productionId)
                .orElseThrow(() -> NotFoundException.of("Production", productionId));
        asset.setAllocatedProductionId(productionId);
        asset.setRentalStart(rentalStart);
        asset.setRentalEnd(rentalEnd);
        asset.setStatus(EquipmentStatus.ALLOCATED);
        EquipmentAsset saved = equipmentRepository.save(asset);
        realtimeEventService.publish(TenantContext.getTenantId(), "EQUIPMENT_ALLOCATED", Map.of(
                "equipmentId", saved.getId(), "name", saved.getName(), "productionId", productionId));
        return saved;
    }

    @Transactional
    @Audited(action = "RELEASE_EQUIPMENT", entityType = "EquipmentAsset")
    public EquipmentAsset release(UUID id) {
        EquipmentAsset asset = get(id);
        asset.setAllocatedProductionId(null);
        asset.setVendorId(null);
        asset.setRentalStart(null);
        asset.setRentalEnd(null);
        if (asset.getStatus() != EquipmentStatus.IN_MAINTENANCE && asset.getStatus() != EquipmentStatus.RETIRED) {
            asset.setStatus(EquipmentStatus.AVAILABLE);
        }
        return equipmentRepository.save(asset);
    }

    @Transactional
    @Audited(action = "RENT_EQUIPMENT", entityType = "EquipmentAsset")
    public EquipmentAsset rentOut(UUID id, UUID vendorId, Instant start, Instant end) {
        EquipmentAsset asset = get(id);
        vendorRepository.findById(vendorId).orElseThrow(() -> NotFoundException.of("Vendor", vendorId));
        asset.setVendorId(vendorId);
        asset.setRentalStart(start);
        asset.setRentalEnd(end);
        asset.setStatus(EquipmentStatus.RENTED_OUT);
        return equipmentRepository.save(asset);
    }

    @Transactional(readOnly = true)
    public EquipmentAsset get(UUID id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Equipment", id));
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRecord> maintenance(UUID equipmentId) {
        if (equipmentId == null) {
            return maintenanceRepository.findAllByOrderByPerformedAtDesc();
        }
        return maintenanceRepository.findByEquipmentIdOrderByPerformedAtDesc(equipmentId);
    }

    @Transactional
    @Audited(action = "LOG_MAINTENANCE", entityType = "MaintenanceRecord")
    public MaintenanceRecord addMaintenance(MaintenanceRecord record) {
        record.setId(null);
        EquipmentAsset asset = get(record.getEquipmentId());
        if (record.getVendorId() != null) {
            vendorRepository.findById(record.getVendorId())
                    .orElseThrow(() -> NotFoundException.of("Vendor", record.getVendorId()));
        }
        MaintenanceRecord saved = maintenanceRepository.save(record);
        if (record.getStatus() == MaintenanceStatus.SCHEDULED || record.getStatus() == MaintenanceStatus.IN_PROGRESS) {
            asset.setStatus(EquipmentStatus.IN_MAINTENANCE);
            equipmentRepository.save(asset);
        }
        if (record.getStatus() == MaintenanceStatus.COMPLETED) {
            completeMaintenance(asset, record);
        }
        return saved;
    }

    @Transactional
    @Audited(action = "COMPLETE_MAINTENANCE", entityType = "MaintenanceRecord")
    public MaintenanceRecord completeMaintenance(UUID id) {
        MaintenanceRecord record = maintenanceRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Maintenance record", id));
        record.setStatus(MaintenanceStatus.COMPLETED);
        if (record.getPerformedAt() == null) {
            record.setPerformedAt(Instant.now());
        }
        EquipmentAsset asset = get(record.getEquipmentId());
        completeMaintenance(asset, record);
        return maintenanceRepository.save(record);
    }

    private void completeMaintenance(EquipmentAsset asset, MaintenanceRecord record) {
        asset.setLastServicedAt(record.getPerformedAt() == null ? Instant.now() : record.getPerformedAt());
        asset.setNextServiceDue(record.getNextDueAt());
        if (asset.getStatus() == EquipmentStatus.IN_MAINTENANCE) {
            asset.setStatus(EquipmentStatus.AVAILABLE);
        }
        equipmentRepository.save(asset);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> stats() {
        List<EquipmentAsset> all = equipmentRepository.findAll();
        long allocated = all.stream().filter(a -> a.getStatus() == EquipmentStatus.ALLOCATED
                || a.getStatus() == EquipmentStatus.RENTED_OUT).count();
        long inMaintenance = all.stream().filter(a -> a.getStatus() == EquipmentStatus.IN_MAINTENANCE).count();
        Map<String, Long> byCategory = new LinkedHashMap<>();
        for (EquipmentCategory category : EquipmentCategory.values()) {
            byCategory.put(category.name(), equipmentRepository.countByCategory(category));
        }
        double utilization = all.isEmpty() ? 0 : Math.round((allocated + inMaintenance) * 1000.0 / all.size()) / 10.0;
        return Map.of(
                "total", all.size(),
                "allocated", allocated,
                "inMaintenance", inMaintenance,
                "utilizationPercent", utilization,
                "byCategory", byCategory,
                "openMaintenance", maintenanceRepository.countByStatus(MaintenanceStatus.SCHEDULED)
        );
    }
}
