package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.service.TenantService;
import com.stagecraft.intelligence.web.dto.TenantView;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "Workspace")
@RestController
@RequestMapping("/api/tenant")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @GetMapping
    public Map<String, Object> overview() {
        return tenantService.overview();
    }

    @PutMapping
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public TenantView update(@RequestBody Map<String, Object> request) {
        return tenantService.update(request);
    }
}
