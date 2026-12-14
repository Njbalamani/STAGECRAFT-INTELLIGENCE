package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.StageStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "stages", indexes = @Index(name = "idx_stages_tenant_venue", columnList = "tenantId,venueId"))
@Getter
@Setter
@NoArgsConstructor
public class Stage extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID venueId;

    @Column(nullable = false)
    private String name;

    private Double width = 20.0;

    private Double depth = 12.0;

    private Double height = 10.0;

    private String stageType = "PROSCENIUM";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private StageStatus status = StageStatus.ACTIVE;

    @Column(length = 4000)
    private String notes;

    private Double gridSize = 0.5;

    private String riggingCapacity = "12 t";
}
