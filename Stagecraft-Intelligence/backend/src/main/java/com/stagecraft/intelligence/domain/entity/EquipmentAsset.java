package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentCategory;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentCondition;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "equipment_assets", indexes = {
        @Index(name = "idx_equipment_tenant_category", columnList = "tenantId,category"),
        @Index(name = "idx_equipment_serial", columnList = "tenantId,serialNumber")
})
@Getter
@Setter
@NoArgsConstructor
public class EquipmentAsset extends TenantAwareEntity {

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private EquipmentCategory category = EquipmentCategory.LIGHTING;

    private String serialNumber;

    private String manufacturer;

    private String model;

    private LocalDate purchaseDate;

    @Column(precision = 14, scale = 2)
    private BigDecimal purchaseCost = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EquipmentCondition condition = EquipmentCondition.EXCELLENT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EquipmentStatus status = EquipmentStatus.AVAILABLE;

    @Column(precision = 12, scale = 2)
    private BigDecimal dailyRate = BigDecimal.ZERO;

    @Column(precision = 14, scale = 2)
    private BigDecimal replacementValue = BigDecimal.ZERO;

    private String location = "Warehouse A";

    private UUID allocatedProductionId;

    private UUID vendorId;

    private Instant rentalStart;

    private Instant rentalEnd;

    private Instant lastServicedAt;

    private Instant nextServiceDue;

    @Column(length = 4000)
    private String notes;

    private String conditionNotes;

    private String imageColor = "#22d3ee";
}
