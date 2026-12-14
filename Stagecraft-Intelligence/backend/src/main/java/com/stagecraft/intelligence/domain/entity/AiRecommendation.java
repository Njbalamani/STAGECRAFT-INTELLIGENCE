package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AiRecommendationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ai_recommendations", indexes = @Index(name = "idx_ai_recs_tenant_status", columnList = "tenantId,status"))
@Getter
@Setter
@NoArgsConstructor
public class AiRecommendation extends TenantAwareEntity {

    private UUID productionId;

    @Column(nullable = false, length = 64)
    private String kind;

    @Column(length = 2000)
    private String prompt;

    @Column(length = 40000)
    private String recommendationJson;

    @Column(length = 12000)
    private String rationale;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private AiRecommendationStatus status = AiRecommendationStatus.PENDING;

    private String modelName;

    private Double confidence;

    private String requestedBy;

    private String decidedBy;

    private Instant decidedAt;

    @Column(length = 2000)
    private String decisionComment;
}
