package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.TimelineStatus;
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
@Table(name = "production_timelines", indexes = @Index(name = "idx_timelines_tenant_production", columnList = "tenantId,productionId"))
@Getter
@Setter
@NoArgsConstructor
public class ProductionTimeline extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID productionId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer revision = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private TimelineStatus status = TimelineStatus.DRAFT;

    @Column(length = 4000)
    private String notes;

    private Instant startAt;

    private Integer startOffsetSeconds = 0;

    private String approvedBy;

    private Instant approvedAt;

    private String createdBy;
}
