package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.BaseEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.TenantStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tenants", uniqueConstraints = @UniqueConstraint(name = "uk_tenants_slug", columnNames = "slug"))
@Getter
@Setter
@NoArgsConstructor
public class Tenant extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 64)
    private String slug;

    @Column(nullable = false, length = 32)
    private String plan = "ENTERPRISE";

    private String region = "us-east";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private TenantStatus status = TenantStatus.ACTIVE;

    private String accentColor = "#7c5cff";

    private String logoText = "SI";

    private Integer seatLimit = 50;
}
