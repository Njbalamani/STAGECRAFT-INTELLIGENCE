package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AssetType;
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
@Table(name = "stage_assets", indexes = @Index(name = "idx_assets_tenant_layout", columnList = "tenantId,layoutId"))
@Getter
@Setter
@NoArgsConstructor
public class StageAsset extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID layoutId;

    @Column(nullable = false)
    private UUID stageId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private AssetType assetType = AssetType.CUSTOM;

    private String modelUrl;

    private Double positionX = 0.0;

    private Double positionY = 0.0;

    private Double positionZ = 0.0;

    private Double rotationX = 0.0;

    private Double rotationY = 0.0;

    private Double rotationZ = 0.0;

    private Double scaleX = 1.0;

    private Double scaleY = 1.0;

    private Double scaleZ = 1.0;

    private Double width = 1.0;

    private Double height = 1.0;

    private Double depth = 1.0;

    private String colorHex = "#7c5cff";

    private String groupId;

    @Column(nullable = false)
    private boolean locked = false;

    @Column(nullable = false)
    private boolean hidden = false;

    @Column(length = 20000)
    private String metadataJson;
}
