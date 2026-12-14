package com.stagecraft.intelligence.common;

import com.stagecraft.intelligence.service.AuditService;
import com.stagecraft.intelligence.service.RealtimeEventService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 10)
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditService auditService;
    private final RealtimeEventService realtimeEventService;

    @Around("@annotation(audited)")
    public Object audit(ProceedingJoinPoint joinPoint, Audited audited) throws Throwable {
        try {
            Object result = joinPoint.proceed();
            String entityId = extractId(result);
            String entityType = audited.entityType().isBlank()
                    ? (result != null ? result.getClass().getSimpleName() : joinPoint.getSignature().getDeclaringType().getSimpleName())
                    : audited.entityType();
            auditService.record(audited.action(), entityType, entityId,
                    audited.details().isBlank() ? joinPoint.getSignature().toShortString() : audited.details(), "SUCCESS");
            if (TenantContext.getTenantId() != null) {
                realtimeEventService.publish(TenantContext.getTenantId(), audited.action(),
                        java.util.Map.of("entityType", entityType, "entityId", entityId == null ? "" : entityId));
            }
            return result;
        } catch (Throwable ex) {
            auditService.record(audited.action(), audited.entityType(), null,
                    "FAILED: " + ex.getMessage(), "FAILURE");
            throw ex;
        }
    }

    private String extractId(Object result) {
        if (result instanceof BaseEntity entity && entity.getId() != null) {
            return entity.getId().toString();
        }
        return null;
    }
}
