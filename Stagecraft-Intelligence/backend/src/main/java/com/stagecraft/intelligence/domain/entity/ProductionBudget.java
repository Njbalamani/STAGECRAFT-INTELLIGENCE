package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.BudgetStatus;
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
import java.util.UUID;

@Entity
@Table(name = "production_budgets", indexes = @Index(name = "idx_budgets_tenant_production", columnList = "tenantId,productionId"))
@Getter
@Setter
@NoArgsConstructor
public class ProductionBudget extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID productionId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer revision = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private BudgetStatus status = BudgetStatus.DRAFT;

    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal plannedEquipment = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal plannedCrew = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal plannedVendor = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal plannedOther = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal actualEquipment = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal actualCrew = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal actualVendor = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal actualOther = BigDecimal.ZERO;

    private Double contingencyPercent = 8.0;

    @Column(length = 4000)
    private String notes;

    private String approvedBy;

    private String revisedBy;

    private String vendorBreakdownJson;

    private String createdBy;
}
