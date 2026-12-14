package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    List<AuditLog> findTop100ByOrderByCreatedAtDesc();

    List<AuditLog> findTop50ByTenantIdOrderByCreatedAtDesc(String tenantId);

    List<AuditLog> findByTenantIdOrderByCreatedAtDesc(String tenantId);
}
