package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.StageAsset;
import com.stagecraft.intelligence.domain.entity.StageLayout;
import com.stagecraft.intelligence.service.LayoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

@Tag(name = "3D Stage Designer")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LayoutController {

    private final LayoutService layoutService;

    @GetMapping("/stages/{stageId}/layouts")
    public List<StageLayout> layouts(@PathVariable UUID stageId) {
        return layoutService.list(stageId);
    }

    @GetMapping("/layouts/{id}")
    public StageLayout get(@PathVariable UUID id) {
        return layoutService.get(id);
    }

    @PostMapping("/stages/{stageId}/layouts")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public StageLayout create(@PathVariable UUID stageId, @RequestBody StageLayout layout) {
        return layoutService.create(stageId, layout);
    }

    @PutMapping("/layouts/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public StageLayout update(@PathVariable UUID id, @RequestBody StageLayout layout) {
        return layoutService.update(id, layout);
    }

    @PostMapping("/layouts/{id}/versions")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public StageLayout saveVersion(@PathVariable UUID id, @RequestBody(required = false) StageLayout layout) {
        return layoutService.saveAsVersion(id, layout);
    }

    @PostMapping("/layouts/{id}/current")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR','LIGHTING_DESIGNER')")
    public StageLayout setCurrent(@PathVariable UUID id) {
        return layoutService.setCurrent(id);
    }

    @DeleteMapping("/layouts/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER')")
    public void delete(@PathVariable UUID id) {
        layoutService.delete(id);
    }

    @GetMapping("/layouts/{id}/assets")
    public List<StageAsset> assets(@PathVariable UUID id) {
        return layoutService.assets(id);
    }

    @GetMapping("/layouts/compare")
    public Map<String, Object> compare(@RequestParam UUID left, @RequestParam UUID right) {
        return layoutService.compare(left, right);
    }

    @GetMapping("/layouts/{id}/export")
    @Operation(summary = "Export the raw scene graph JSON")
    public ResponseEntity<String> export(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"stage-layout-" + id + ".json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(layoutService.exportGraph(id));
    }
}
