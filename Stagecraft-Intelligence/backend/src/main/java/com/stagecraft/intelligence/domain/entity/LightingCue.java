package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "lighting_cues", indexes = {
        @Index(name = "idx_cues_tenant_production", columnList = "tenantId,productionId"),
        @Index(name = "idx_cues_scene", columnList = "sceneId")
})
@Getter
@Setter
@NoArgsConstructor
public class LightingCue extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID productionId;

    private UUID sceneId;

    @Column(nullable = false)
    private Double cueNumber = 1.0;

    @Column(nullable = false)
    private String label;

    private Double fadeInSeconds = 2.0;

    private Double fadeOutSeconds = 2.0;

    @Column(length = 200000)
    private String stateJson;

    @Column(length = 4000)
    private String notes;

    @Column(nullable = false)
    private boolean approved = false;

    private String approvedBy;

    private Instant approvedAt;

    private String createdBy;
}
