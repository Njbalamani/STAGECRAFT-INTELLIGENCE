package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.ProductionScene;
import com.stagecraft.intelligence.domain.entity.ProductionTimeline;
import com.stagecraft.intelligence.domain.entity.ShowProduction;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ProductionStatus;
import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.service.ProductionService;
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

@Tag(name = "Productions and Timelines")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductionController {

    private final ProductionService productionService;

    @GetMapping("/productions")
    public List<ShowProduction> list(@RequestParam(required = false) ProductionStatus status) {
        return productionService.list(status);
    }

    @GetMapping("/productions/{id}")
    public ShowProduction get(@PathVariable UUID id) {
        return productionService.get(id);
    }

    @GetMapping("/productions/{id}/detail")
    public Map<String, Object> detail(@PathVariable UUID id) {
        return productionService.detail(id);
    }

    @PostMapping("/productions")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public ShowProduction create(@RequestBody ShowProduction production) {
        return productionService.create(production);
    }

    @PutMapping("/productions/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public ShowProduction update(@PathVariable UUID id, @RequestBody ShowProduction production) {
        return productionService.update(id, production);
    }

    @PutMapping("/productions/{id}/status")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public ShowProduction status(@PathVariable UUID id, @RequestParam ProductionStatus status) {
        return productionService.changeStatus(id, status);
    }

    @DeleteMapping("/productions/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER')")
    public void delete(@PathVariable UUID id) {
        productionService.delete(id);
    }

    @GetMapping("/productions/{id}/timelines")
    public List<ProductionTimeline> timelines(@PathVariable UUID id) {
        return productionService.timelines(id);
    }

    @PostMapping("/productions/{id}/timelines")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public ProductionTimeline createTimeline(@PathVariable UUID id,
                                             @RequestBody ProductionTimeline timeline,
                                             @RequestParam(defaultValue = "true") boolean copyPreviousScenes) {
        return productionService.createTimeline(id, timeline, copyPreviousScenes);
    }

    @GetMapping("/timelines/{id}")
    public ProductionTimeline timeline(@PathVariable UUID id,
                                       @RequestParam(required = false) Boolean scenes) {
        return productionService.timelines(id).stream().findFirst().orElse(null);
    }

    @PutMapping("/timelines/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public ProductionTimeline updateTimeline(@PathVariable UUID id, @RequestBody ProductionTimeline timeline) {
        return productionService.updateTimeline(id, timeline);
    }

    @PostMapping("/timelines/{id}/approve")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public ProductionTimeline approveTimeline(@PathVariable UUID id, @AuthenticationPrincipal JwtPrincipal principal) {
        return productionService.approveTimeline(id, principal.email());
    }

    @PostMapping("/timelines/{id}/lock")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','TECHNICAL_DIRECTOR')")
    public ProductionTimeline lockTimeline(@PathVariable UUID id) {
        return productionService.lockTimeline(id);
    }

    @GetMapping("/timelines/{id}/analysis")
    public Map<String, Object> analysis(@PathVariable UUID id) {
        return productionService.analyzeTimeline(id);
    }

    @GetMapping("/timelines/{id}/scenes")
    public List<ProductionScene> scenes(@PathVariable UUID id) {
        return productionService.scenes(id);
    }

    @PostMapping("/timelines/{id}/scenes")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public ProductionScene createScene(@PathVariable UUID id, @RequestBody ProductionScene scene) {
        return productionService.createScene(id, scene);
    }

    @PutMapping("/scenes/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public ProductionScene updateScene(@PathVariable UUID id, @RequestBody ProductionScene scene) {
        return productionService.updateScene(id, scene);
    }

    @DeleteMapping("/scenes/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public void deleteScene(@PathVariable UUID id) {
        productionService.deleteScene(id);
    }

    @PostMapping("/timelines/{id}/scenes/reorder")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public List<ProductionScene> reorder(@PathVariable UUID id, @RequestBody List<UUID> orderedSceneIds) {
        return productionService.reorderScenes(id, orderedSceneIds);
    }
}
