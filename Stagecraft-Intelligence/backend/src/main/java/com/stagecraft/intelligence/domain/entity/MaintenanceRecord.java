package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MaintenanceStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MaintenanceType;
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
import java.util.UUID;

@Entity
@Table(name = "maintenance_records", indexes = @Index(name = "idx_maintenance_tenant_equipment", columnList = "tenantId,equipmentId"))
@Getter
@Setter
@NoArgsConstructor
public class MaintenanceRecord extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID equipmentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private MaintenanceType type = MaintenanceType.PREVENTIVE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private MaintenanceStatus status = MaintenanceStatus.SCHEDULED;

    private Instant performedAt;

    private Instant nextDueAt;

    private String performedBy;

    @Column(length = 4000)
    private String description;

    @Column(precision = 12, scale = 2)
    private BigDecimal cost = BigDecimal.ZERO;

    private Double downtimeHours = 0.0;

    private UUID vendorId;

    private String certificateRef;
}
