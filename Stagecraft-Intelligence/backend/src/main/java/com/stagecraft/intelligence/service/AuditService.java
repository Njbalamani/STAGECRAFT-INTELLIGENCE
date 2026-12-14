package com.stagecraft.intelligence.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.AuditLog;
import com.stagecraft.intelligence.repository.AuditLogRepository;
import com.stagecraft.intelligence.security.JwtPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final RealtimeEventService realtimeEventService;
    private final ObjectMapper objectMapper;

    public void record(String action, String entityType, String entityId, String details, String outcome) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = null;
            String role = null;
            String tenantId = TenantContext.getTenantId();
            if (authentication != null && authentication.getPrincipal() instanceof JwtPrincipal principal) {
                email = principal.email();
                role = principal.role().name();
                if (tenantId == null) {
                    tenantId = principal.tenantId();
                }
            }
            HttpServletRequest request = currentRequest();

            AuditLog entry = new AuditLog();
            entry.setTenantId(tenantId);
            entry.setAction(action);
            entry.setEntityType(entityType);
            entry.setEntityId(entityId);
            entry.setActorEmail(email);
            entry.setActorRole(role);
            entry.setDetails(details);
            entry.setOutcome(outcome);
            if (request != null) {
                entry.setIpAddress(resolveIp(request));
                entry.setRequestMethod(request.getMethod());
                entry.setRequestPath(request.getRequestURI());
            }
            auditLogRepository.save(entry);

            if (tenantId != null) {
                try {
                    realtimeEventService.publish(tenantId, "audit", objectMapper.readTree(objectMapper.writeValueAsString(entry)));
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ex) {
            log.warn("Unable to persist audit entry for {}: {}", action, ex.getMessage());
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String resolveIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
