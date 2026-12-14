package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.IncidentRecord;
import com.stagecraft.intelligence.domain.entity.RiskEntry;
import com.stagecraft.intelligence.domain.entity.SafetyInspection;
import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.service.SafetyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Safety and Incidents")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SafetyController {

    private final SafetyService safetyService;

    @GetMapping("/safety/inspections")
    public List<SafetyInspection> inspections(@RequestParam(required = false) UUID venueId) {
        return safetyService.inspections(venueId);
    }

    @PostMapping("/safety/inspections")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER')")
    public SafetyInspection createInspection(@RequestBody SafetyInspection inspection) {
        return safetyService.createInspection(inspection);
    }

    @PutMapping("/safety/inspections/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER')")
    public SafetyInspection updateInspection(@PathVariable UUID id, @RequestBody SafetyInspection inspection) {
        return safetyService.updateInspection(id, inspection);
    }

    @PostMapping("/safety/inspections/{id}/approve")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','SAFETY_OFFICER','TECHNICAL_DIRECTOR')")
    public SafetyInspection approveInspection(@PathVariable UUID id,
                                              @AuthenticationPrincipal JwtPrincipal principal) {
        return safetyService.approveInspection(id, principal.email());
    }

    @GetMapping("/safety/incidents")
    public List<IncidentRecord> incidents(@RequestParam(required = false) UUID venueId) {
        return safetyService.incidents(venueId);
    }

    @PostMapping("/safety/incidents")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER','CREW')")
    public IncidentRecord createIncident(@RequestBody IncidentRecord incident) {
        return safetyService.createIncident(incident);
    }

    @PutMapping("/safety/incidents/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER')")
    public IncidentRecord updateIncident(@PathVariable UUID id, @RequestBody IncidentRecord incident) {
        return safetyService.updateIncident(id, incident);
    }

    @GetMapping("/safety/risks")
    public List<RiskEntry> risks(@RequestParam(required = false) UUID venueId) {
        return safetyService.risks(venueId);
    }

    @PostMapping("/safety/risks")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER')")
    public RiskEntry createRisk(@RequestBody RiskEntry risk) {
        return safetyService.createRisk(risk);
    }

    @PutMapping("/safety/risks/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','SAFETY_OFFICER')")
    public RiskEntry updateRisk(@PathVariable UUID id, @RequestBody RiskEntry risk) {
        return safetyService.updateRisk(id, risk);
    }

    @DeleteMapping("/safety/risks/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','SAFETY_OFFICER')")
    public void deleteRisk(@PathVariable UUID id) {
        safetyService.deleteRisk(id);
    }

    @GetMapping("/safety/stats")
    public Map<String, Object> stats() {
        return safetyService.stats();
    }
}
