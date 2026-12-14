package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.Tenant;
import com.stagecraft.intelligence.repository.TenantRepository;
import com.stagecraft.intelligence.web.dto.TenantView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    @Transactional(readOnly = true)
    public Tenant getCurrent() {
        UUID tenantId = UUID.fromString(TenantContext.requireTenantId());
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> NotFoundException.of("Workspace", tenantId));
    }

    @Transactional
    @Audited(action = "UPDATE_WORKSPACE", entityType = "Tenant")
    public TenantView update(Map<String, Object> request) {
        Tenant tenant = getCurrent();
        if (request.get("name") != null) {
            tenant.setName(String.valueOf(request.get("name")));
        }
        if (request.get("accentColor") != null) {
            tenant.setAccentColor(String.valueOf(request.get("accentColor")));
        }
        if (request.get("logoText") != null) {
            tenant.setLogoText(String.valueOf(request.get("logoText")));
        }
        if (request.get("region") != null) {
            tenant.setRegion(String.valueOf(request.get("region")));
        }
        Tenant saved = tenantRepository.save(tenant);
        return AuthService.toTenantView(saved);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> overview() {
        Tenant tenant = getCurrent();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tenant", AuthService.toTenantView(tenant));
        result.put("status", tenant.getStatus());
        result.put("seatLimit", tenant.getSeatLimit());
        return result;
    }
}
