package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ApprovalStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ApprovalType;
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
@Table(name = "approval_requests", indexes = @Index(name = "idx_approvals_tenant_status", columnList = "tenantId,status"))
@Getter
@Setter
@NoArgsConstructor
public class ApprovalRequest extends TenantAwareEntity {

    @Column(nullable = false)
    private String entityType;

    @Column(nullable = false)
    private UUID entityId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ApprovalType type = ApprovalType.TECHNICAL;

    @Column(nullable = false)
    private String title;

    private String requestedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ApprovalStatus status = ApprovalStatus.PENDING;

    private String decidedBy;

    @Column(length = 4000)
    private String comment;

    private Instant decidedAt;

    @Column(length = 20000)
    private String payloadJson;

    private UUID productionId;

    private Instant dueAt;
}
