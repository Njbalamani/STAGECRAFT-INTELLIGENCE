package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "lighting_presets", indexes = @Index(name = "idx_presets_tenant_stage", columnList = "tenantId,stageId"))
@Getter
@Setter
@NoArgsConstructor
public class LightingPreset extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID stageId;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(length = 200000)
    private String configJson;

    private boolean favorite = false;

    private String colorHex = "#22d3ee";

    private String createdBy;
}
