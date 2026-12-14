package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.Stage;
import com.stagecraft.intelligence.service.StageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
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
import java.util.UUID;

@Tag(name = "Stages")
@RestController
@RequestMapping("/api/stages")
@RequiredArgsConstructor
public class StageController {

    private final StageService stageService;

    @GetMapping
    public List<Stage> list(@RequestParam(required = false) UUID venueId) {
        return stageService.list(venueId);
    }

    @GetMapping("/{id}")
    public Stage get(@PathVariable UUID id) {
        return stageService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public Stage create(@RequestBody Stage stage) {
        if (stage.getVenueId() == null) {
            throw new IllegalArgumentException("venueId is required");
        }
        return stageService.create(stage);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public Stage update(@PathVariable UUID id, @RequestBody Stage stage) {
        return stageService.update(id, stage);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER')")
    public void delete(@PathVariable UUID id) {
        stageService.delete(id);
    }
}
