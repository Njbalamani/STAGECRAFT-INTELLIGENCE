package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.InspectionStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.RiskLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "safety_inspections", indexes = @Index(name = "idx_inspections_tenant_venue", columnList = "tenantId,venueId"))
@Getter
@Setter
@NoArgsConstructor
public class SafetyInspection extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID venueId;

    private UUID stageId;

    private UUID productionId;

    @Column(nullable = false)
    private String inspectionType = "GENERAL";

    private Instant scheduledAt;

    private Instant completedAt;

    private String inspectorName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private InspectionStatus status = InspectionStatus.SCHEDULED;

    @Column(length = 8000)
    private String findings;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private RiskLevel riskLevel = RiskLevel.LOW;

    @Column(length = 200000)
    private String checklistJson;

    private String approvedBy;

    private Instant approvedAt;

    private String certificateRef;

    private String reviewedBy;
}
