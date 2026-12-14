package com.stagecraft.intelligence.config;

import com.stagecraft.intelligence.common.TenantContext;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<String> {

    private final String fallback;

    public TenantIdentifierResolver(@Value("${app.tenant.fallback:public}") String fallback) {
        this.fallback = fallback;
    }

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenantId = TenantContext.getTenantId();
        return tenantId == null || tenantId.isBlank() ? fallback : tenantId;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
