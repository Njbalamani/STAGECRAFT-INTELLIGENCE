package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.EquipmentAsset;
import com.stagecraft.intelligence.domain.entity.MaintenanceRecord;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentCategory;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentStatus;
import com.stagecraft.intelligence.service.EquipmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Equipment and Assets")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @GetMapping("/equipment")
    public List<EquipmentAsset> list(@RequestParam(required = false) EquipmentCategory category,
                                     @RequestParam(required = false) EquipmentStatus status,
                                     @RequestParam(required = false) String search) {
        return equipmentService.list(category, status, search);
    }

    @GetMapping("/equipment/{id}")
    public EquipmentAsset get(@PathVariable UUID id) {
        return equipmentService.get(id);
    }

    @PostMapping("/equipment")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public EquipmentAsset create(@RequestBody EquipmentAsset asset) {
        return equipmentService.create(asset);
    }

    @PutMapping("/equipment/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER')")
    public EquipmentAsset update(@PathVariable UUID id, @RequestBody EquipmentAsset asset) {
        return equipmentService.update(id, asset);
    }

    @DeleteMapping("/equipment/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER')")
    public void delete(@PathVariable UUID id) {
        equipmentService.delete(id);
    }

    @PostMapping("/equipment/{id}/allocate")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public EquipmentAsset allocate(@PathVariable UUID id,
                                   @RequestParam UUID productionId,
                                   @RequestParam(required = false) Instant rentalStart,
                                   @RequestParam(required = false) Instant rentalEnd) {
        return equipmentService.allocate(id, productionId, rentalStart, rentalEnd);
    }

    @PostMapping("/equipment/{id}/release")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public EquipmentAsset release(@PathVariable UUID id) {
        return equipmentService.release(id);
    }

    @PostMapping("/equipment/{id}/rent")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','FINANCE')")
    public EquipmentAsset rent(@PathVariable UUID id,
                               @RequestParam UUID vendorId,
                               @RequestParam(required = false) Instant start,
                               @RequestParam(required = false) Instant end) {
        return equipmentService.rentOut(id, vendorId, start, end);
    }

    @GetMapping("/maintenance")
    public List<MaintenanceRecord> maintenance(@RequestParam(required = false) UUID equipmentId) {
        return equipmentService.maintenance(equipmentId);
    }

    @PostMapping("/maintenance")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER')")
    public MaintenanceRecord addMaintenance(@RequestBody MaintenanceRecord record) {
        return equipmentService.addMaintenance(record);
    }

    @PostMapping("/maintenance/{id}/complete")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER')")
    public MaintenanceRecord complete(@PathVariable UUID id) {
        return equipmentService.completeMaintenance(id);
    }

    @GetMapping("/equipment/stats")
    public Map<String, Object> stats() {
        return equipmentService.stats();
    }
}
