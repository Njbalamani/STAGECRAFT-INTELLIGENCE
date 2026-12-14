package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.CrewRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "crew_members", indexes = @Index(name = "idx_crew_tenant_role", columnList = "tenantId,role"))
@Getter
@Setter
@NoArgsConstructor
public class CrewMember extends TenantAwareEntity {

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String email;

    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CrewRole role = CrewRole.GENERAL;

    @Column(length = 4000)
    private String skills;

    @Column(precision = 12, scale = 2)
    private BigDecimal hourlyRate = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean active = true;

    @Column(length = 20000)
    private String availabilityJson;

    private String city;

    private String avatarColor = "#22d3ee";

    private String unionAffiliation;

    private Integer yearsExperience = 0;
}
