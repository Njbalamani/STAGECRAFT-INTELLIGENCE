package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.LightingCue;
import com.stagecraft.intelligence.domain.entity.LightingFixture;
import com.stagecraft.intelligence.domain.entity.LightingPreset;
import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.service.LightingService;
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

@Tag(name = "Lighting and Visual Production")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LightingController {

    private final LightingService lightingService;

    @GetMapping("/fixtures")
    public List<LightingFixture> fixtures(@RequestParam(required = false) UUID stageId) {
        return lightingService.fixtures(stageId);
    }

    @PostMapping("/fixtures")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public LightingFixture createFixture(@RequestBody LightingFixture fixture) {
        return lightingService.createFixture(fixture);
    }

    @PutMapping("/fixtures/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public LightingFixture updateFixture(@PathVariable UUID id, @RequestBody LightingFixture fixture) {
        return lightingService.updateFixture(id, fixture);
    }

    @DeleteMapping("/fixtures/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','TECHNICAL_DIRECTOR')")
    public void deleteFixture(@PathVariable UUID id) {
        lightingService.deleteFixture(id);
    }

    @PostMapping("/fixtures/{id}/test")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public Map<String, Object> testFixture(@PathVariable UUID id,
                                           @RequestParam(required = false) Integer intensity) {
        return lightingService.testFixture(id, intensity);
    }

    @GetMapping("/presets")
    public List<LightingPreset> presets(@RequestParam(required = false) UUID stageId) {
        return lightingService.presets(stageId);
    }

    @PostMapping("/presets")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public LightingPreset createPreset(@RequestBody LightingPreset preset) {
        return lightingService.createPreset(preset);
    }

    @PutMapping("/presets/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public LightingPreset updatePreset(@PathVariable UUID id, @RequestBody LightingPreset preset) {
        return lightingService.updatePreset(id, preset);
    }

    @DeleteMapping("/presets/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public void deletePreset(@PathVariable UUID id) {
        lightingService.deletePreset(id);
    }

    @GetMapping("/cues")
    public List<LightingCue> cues(@RequestParam(required = false) UUID productionId) {
        return lightingService.cues(productionId);
    }

    @PostMapping("/cues")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public LightingCue createCue(@RequestBody LightingCue cue) {
        return lightingService.createCue(cue);
    }

    @PutMapping("/cues/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public LightingCue updateCue(@PathVariable UUID id, @RequestBody LightingCue cue) {
        return lightingService.updateCue(id, cue);
    }

    @PostMapping("/cues/{id}/approve")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public LightingCue approveCue(@PathVariable UUID id, @AuthenticationPrincipal JwtPrincipal principal) {
        return lightingService.approveCue(id, principal.email());
    }

    @DeleteMapping("/cues/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public void deleteCue(@PathVariable UUID id) {
        lightingService.deleteCue(id);
    }

    @GetMapping("/lighting/rehearsal-preview")
    public Map<String, Object> rehearsalPreview(@RequestParam UUID productionId,
                                                @RequestParam(required = false) UUID sceneId) {
        return lightingService.rehearsalPreview(productionId, sceneId);
    }

    @GetMapping("/lighting/stats")
    public Map<String, Object> stats() {
        return lightingService.stats();
    }

    @GetMapping("/lighting/simulation-notice")
    public Map<String, Object> simulationNotice() {
        return Map.of(
                "simulation", true,
                "disclaimer", LightingService.SIMULATION_DISCLAIMER,
                "standard", "Visual preview does not validate DMX levels, power load, heat or photometric output.");
    }
}
