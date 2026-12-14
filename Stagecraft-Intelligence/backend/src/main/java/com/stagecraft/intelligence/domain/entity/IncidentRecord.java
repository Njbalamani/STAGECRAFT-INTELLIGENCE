package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.IncidentSeverity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.IncidentStatus;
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
@Table(name = "incident_records", indexes = @Index(name = "idx_incidents_tenant_venue", columnList = "tenantId,venueId"))
@Getter
@Setter
@NoArgsConstructor
public class IncidentRecord extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID venueId;

    private UUID productionId;

    @Column(nullable = false)
    private Instant occurredAt;

    private String reportedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private IncidentSeverity severity = IncidentSeverity.LOW;

    @Column(nullable = false, length = 64)
    private String category = "TECHNICAL";

    @Column(length = 8000)
    private String description;

    @Column(length = 8000)
    private String actionsTaken;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private IncidentStatus status = IncidentStatus.OPEN;

    @Column(length = 8000)
    private String resolutionNotes;

    private Instant closedAt;

    private String assignedTo;

    private String locationDetail;
}
