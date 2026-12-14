package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.FixtureType;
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
@Table(name = "lighting_fixtures", indexes = @Index(name = "idx_fixtures_tenant_stage", columnList = "tenantId,stageId"))
@Getter
@Setter
@NoArgsConstructor
public class LightingFixture extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID stageId;

    @Column(nullable = false)
    private String name;

    private String manufacturer;

    private String model;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private FixtureType fixtureType = FixtureType.MOVING_HEAD;

    private Integer dmxUniverse = 1;

    private Integer dmxAddress = 1;

    private Integer channelCount = 32;

    private Integer powerWatts = 800;

    private Double positionX = 0.0;

    private Double positionY = 8.0;

    private Double positionZ = 0.0;

    private Double rotationDegrees = 0.0;

    private String colorHex = "#7c5cff";

    private Integer intensity = 75;

    private Double panDegrees = 0.0;

    private Double tiltDegrees = -35.0;

    private Double zoomDegrees = 18.0;

    @Column(nullable = false)
    private boolean active = true;

    @Column(length = 2000)
    private String notes;
}
