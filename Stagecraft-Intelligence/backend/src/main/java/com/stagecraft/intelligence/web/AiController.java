package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.common.AiUnavailableException;
import com.stagecraft.intelligence.domain.entity.AiRecommendation;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AiRecommendationStatus;
import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.service.AiAssistantService;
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

@Tag(name = "AI Production Assistant")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiAssistantService assistantService;

    @GetMapping("/health")
    public Map<String, Object> health() {
        return assistantService.health();
    }

    @GetMapping("/models")
    public Map<String, Object> models() {
        try {
            return assistantService.models();
        } catch (AiUnavailableException ex) {
            return Map.of("status", "offline", "models", List.of(),
                    "detail", "AI service is not reachable");
        }
    }

    @PostMapping("/summarize")
    public Map<String, Object> summarize(@RequestBody Map<String, Object> body) {
        return assistantService.summarize(body);
    }

    @PostMapping("/forecast/{productionId}")
    public Map<String, Object> forecast(@PathVariable UUID productionId) {
        return assistantService.forecast(productionId);
    }

    @PostMapping("/conflicts/{productionId}")
    public Map<String, Object> conflicts(@PathVariable UUID productionId) {
        return assistantService.conflicts(productionId);
    }

    @PostMapping("/cost/{productionId}")
    public Map<String, Object> cost(@PathVariable UUID productionId) {
        return assistantService.cost(productionId);
    }

    @PostMapping("/maintenance-risk/{equipmentId}")
    public Map<String, Object> maintenanceRisk(@PathVariable UUID equipmentId) {
        return assistantService.maintenanceRisk(equipmentId);
    }

    @PostMapping("/report/{productionId}")
    public Map<String, Object> report(@PathVariable UUID productionId) {
        return assistantService.report(productionId);
    }

    @GetMapping("/recommendations")
    public List<AiRecommendation> recommendations(
            @RequestParam(required = false) AiRecommendationStatus status) {
        return assistantService.recommendations(status);
    }

    @PostMapping("/recommendations")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER','FINANCE','SAFETY_OFFICER')")
    public AiRecommendation saveRecommendation(@RequestBody Map<String, Object> body,
                                               @AuthenticationPrincipal JwtPrincipal principal) {
        return assistantService.saveRecommendation(body, principal.email());
    }

    @PostMapping("/recommendations/{id}/decision")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public AiRecommendation decide(@PathVariable UUID id,
                                   @RequestBody Map<String, Object> body,
                                   @AuthenticationPrincipal JwtPrincipal principal) {
        boolean approved = Boolean.parseBoolean(String.valueOf(body.get("approved")));
        String comment = body.get("comment") == null ? null : String.valueOf(body.get("comment"));
        return assistantService.decideRecommendation(id, approved, comment, principal.email());
    }
}
