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
@Table(name = "stage_layouts", indexes = {
        @Index(name = "idx_layouts_tenant_stage", columnList = "tenantId,stageId"),
        @Index(name = "idx_layouts_stage_version", columnList = "stageId,revision")
})
@Getter
@Setter
@NoArgsConstructor
public class StageLayout extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID stageId;

    @Column(nullable = false)
    private UUID venueId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer revision = 1;

    @Column(nullable = false)
    private boolean current = true;

    @Column(length = 1000000)
    private String sceneGraphJson;

    @Column(length = 20000)
    private String cameraJson;

    @Column(length = 4000)
    private String notes;

    private String createdBy;

    private String thumbnailData;
}
