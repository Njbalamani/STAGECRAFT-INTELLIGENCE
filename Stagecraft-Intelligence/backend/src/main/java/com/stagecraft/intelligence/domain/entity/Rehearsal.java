package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.RehearsalStatus;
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
@Table(name = "rehearsals", indexes = @Index(name = "idx_rehearsals_tenant_production", columnList = "tenantId,productionId"))
@Getter
@Setter
@NoArgsConstructor
public class Rehearsal extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID productionId;

    private UUID timelineId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Instant startTime;

    @Column(nullable = false)
    private Instant endTime;

    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private RehearsalStatus status = RehearsalStatus.SCHEDULED;

    private UUID leadCrewId;

    @Column(length = 4000)
    private String agenda;

    @Column(length = 4000)
    private String notes;
}
