package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.ApprovalRequest;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ApprovalStatus;
import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.service.ApprovalService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Approvals")
@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @GetMapping
    public List<ApprovalRequest> list(@RequestParam(required = false) ApprovalStatus status) {
        return approvalService.list(status);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER','FINANCE')")
    public ApprovalRequest create(@RequestBody ApprovalRequest request) {
        return approvalService.create(request);
    }

    @PostMapping("/{id}/decision")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER','FINANCE')")
    public ApprovalRequest decide(@PathVariable UUID id,
                                  @RequestBody Map<String, Object> body,
                                  @AuthenticationPrincipal JwtPrincipal principal) {
        boolean approved = Boolean.parseBoolean(String.valueOf(body.get("approved")));
        String comment = body.get("comment") == null ? null : String.valueOf(body.get("comment"));
        return approvalService.decide(id, approved, comment, principal.email());
    }
}
