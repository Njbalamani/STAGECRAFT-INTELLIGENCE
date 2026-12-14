package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_tenant_created", columnList = "tenantId,createdAt"),
        @Index(name = "idx_audit_entity", columnList = "entityType,entityId")
})
@Getter
@Setter
@NoArgsConstructor
public class AuditLog extends BaseEntity {

    @Column(length = 64)
    private String tenantId;

    @Column(nullable = false, length = 120)
    private String action;

    @Column(length = 80)
    private String entityType;

    @Column(length = 80)
    private String entityId;

    private String actorEmail;

    private String actorRole;

    @Column(length = 20000)
    private String details;

    private String ipAddress;

    private String outcome = "SUCCESS";

    private String requestMethod;

    private String requestPath;
}
