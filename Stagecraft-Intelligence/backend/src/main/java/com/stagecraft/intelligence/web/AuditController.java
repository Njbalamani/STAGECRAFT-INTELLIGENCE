package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.AuditLog;
import com.stagecraft.intelligence.repository.AuditLogRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Audit Trail")
@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping
    public List<AuditLog> recent(@RequestParam(defaultValue = "50") int limit) {
        List<AuditLog> logs = auditLogRepository
                .findTop50ByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId());
        return logs.stream().limit(Math.max(1, Math.min(limit, 100))).toList();
    }
}
