package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AssignmentStatus;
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

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "crew_assignments", indexes = {
        @Index(name = "idx_assignments_tenant_production", columnList = "tenantId,productionId"),
        @Index(name = "idx_assignments_crew", columnList = "crewMemberId")
})
@Getter
@Setter
@NoArgsConstructor
public class CrewAssignment extends TenantAwareEntity {

    @Column(nullable = false)
    private UUID crewMemberId;

    @Column(nullable = false)
    private UUID productionId;

    private UUID rehearsalId;

    @Column(nullable = false)
    private String taskTitle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CrewRole role = CrewRole.GENERAL;

    @Column(nullable = false)
    private Instant shiftStart;

    @Column(nullable = false)
    private Instant shiftEnd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private AssignmentStatus status = AssignmentStatus.ASSIGNED;

    @Column(length = 4000)
    private String notes;

    private Instant completedAt;

    private String approvedBy;

    private String completionNotes;
}
