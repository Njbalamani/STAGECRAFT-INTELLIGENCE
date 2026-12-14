package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "venues", indexes = @Index(name = "idx_venues_tenant_name", columnList = "tenantId,name"))
@Getter
@Setter
@NoArgsConstructor
public class Venue extends TenantAwareEntity {

    @Column(nullable = false)
    private String name;

    private String city;

    private String country;

    private String address;

    private Integer capacity;

    private String venueType = "ARENA";

    @Column(length = 4000)
    private String description;

    private String contactEmail;

    private String timezone = "UTC";

    private Double latitude;

    private Double longitude;

    @Column(length = 200000)
    private String digitalTwinJson;

    private String thumbnailColor = "#1a1740";
}
