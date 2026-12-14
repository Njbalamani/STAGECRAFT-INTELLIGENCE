package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.RiskStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "risk_entries", indexes = @Index(name = "idx_risks_tenant_venue", columnList = "tenantId,venueId"))
@Getter
@Setter
@NoArgsConstructor
public class RiskEntry extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID venueId;

    private UUID productionId;

    @Column(nullable = false)
    private String hazard;

    @Column(nullable = false, length = 64)
    private String category = "OPERATIONAL";

    private Integer likelihood = 3;

    private Integer impact = 3;

    @Column(length = 8000)
    private String mitigation;

    private String owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private RiskStatus status = RiskStatus.OPEN;

    private LocalDate reviewDate;

    private String residualNotes;

    public int getResidualScore() {
        int l = likelihood == null ? 0 : likelihood;
        int i = impact == null ? 0 : impact;
        return l * i;
    }
}
