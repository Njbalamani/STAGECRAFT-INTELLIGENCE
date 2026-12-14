package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.SceneType;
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
@Table(name = "production_scenes", indexes = {
        @Index(name = "idx_scenes_tenant_timeline", columnList = "tenantId,timelineId"),
        @Index(name = "idx_scenes_order", columnList = "timelineId,orderIndex")
})
@Getter
@Setter
@NoArgsConstructor
public class ProductionScene extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID timelineId;

    @Column(nullable = false)
    private UUID productionId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private SceneType sceneType = SceneType.PERFORMANCE;

    @Column(nullable = false)
    private Integer orderIndex = 0;

    @Column(nullable = false)
    private Integer startOffsetSeconds = 0;

    @Column(nullable = false)
    private Integer durationSeconds = 300;

    @Column(length = 4000)
    private String dependencyIds;

    @Column(length = 4000)
    private String notes;

    private String stageCueColor = "#7c5cff";

    @Column(nullable = false)
    private boolean locked = false;
}
