package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.CrewAssignment;
import com.stagecraft.intelligence.domain.entity.CrewMember;
import com.stagecraft.intelligence.domain.enums.DomainEnums.CrewRole;
import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.service.CrewService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Production Teams")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CrewController {

    private final CrewService crewService;

    @GetMapping("/crew")
    public List<CrewMember> crew(@RequestParam(required = false) String search,
                                 @RequestParam(required = false) CrewRole role) {
        return crewService.crew(search, role);
    }

    @PostMapping("/crew")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public CrewMember createCrew(@RequestBody CrewMember member) {
        return crewService.createCrew(member);
    }

    @PutMapping("/crew/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public CrewMember updateCrew(@PathVariable UUID id, @RequestBody CrewMember member) {
        return crewService.updateCrew(id, member);
    }

    @DeleteMapping("/crew/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER')")
    public void deleteCrew(@PathVariable UUID id) {
        crewService.deleteCrew(id);
    }

    @GetMapping("/assignments")
    public List<CrewAssignment> assignments(@RequestParam(required = false) UUID productionId,
                                            @RequestParam(required = false) UUID crewId,
                                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
                                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return crewService.assignments(productionId, crewId, from, to);
    }

    @PostMapping("/assignments")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public CrewAssignment createAssignment(@RequestBody CrewAssignment assignment) {
        return crewService.createAssignment(assignment);
    }

    @PutMapping("/assignments/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public CrewAssignment updateAssignment(@PathVariable UUID id, @RequestBody CrewAssignment assignment) {
        return crewService.updateAssignment(id, assignment);
    }

    @PostMapping("/assignments/{id}/complete")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','CREW')")
    public CrewAssignment completeAssignment(@PathVariable UUID id,
                                              @AuthenticationPrincipal JwtPrincipal principal,
                                              @RequestBody(required = false) Map<String, String> body) {
        String notes = body == null ? null : body.get("completionNotes");
        return crewService.completeAssignment(id, principal.email(), notes);
    }

    @DeleteMapping("/assignments/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public void deleteAssignment(@PathVariable UUID id) {
        crewService.deleteAssignment(id);
    }

    @GetMapping("/crew/schedule")
    public Map<String, Object> schedule(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return crewService.schedule(from, to);
    }

    @GetMapping("/crew/stats")
    public Map<String, Object> stats() {
        return crewService.stats();
    }
}
