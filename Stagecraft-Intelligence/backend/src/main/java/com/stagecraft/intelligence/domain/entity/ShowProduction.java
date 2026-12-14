package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ProductionStatus;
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
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "show_productions", indexes = @Index(name = "idx_productions_tenant_status", columnList = "tenantId,status"))
@Getter
@Setter
@NoArgsConstructor
public class ShowProduction extends TenantAwareEntity {

    @Column(nullable = false)
    private String name;

    private String code;

    private String client;

    private UUID venueId;

    private UUID stageId;

    private LocalDate startDate;

    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private ProductionStatus status = ProductionStatus.DRAFT;

    @Column(length = 4000)
    private String description;

    private String technicalDirector;

    private String producerEmail;

    @Column(precision = 14, scale = 2)
    private BigDecimal contractValue = BigDecimal.ZERO;

    private String accentColor = "#7c5cff";

    private String heroTagline;

    private UUID coverMediaId;

    private String region = "us-east";
}
