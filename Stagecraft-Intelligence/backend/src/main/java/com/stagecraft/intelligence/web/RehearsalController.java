package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.Rehearsal;
import com.stagecraft.intelligence.service.RehearsalService;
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

@Tag(name = "Rehearsals")
@RestController
@RequestMapping("/api/rehearsals")
@RequiredArgsConstructor
public class RehearsalController {

    private final RehearsalService rehearsalService;

    @GetMapping
    public List<Rehearsal> list(@RequestParam(required = false) UUID productionId,
                                @RequestParam(defaultValue = "false") boolean upcoming) {
        return rehearsalService.list(productionId, upcoming);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public Rehearsal create(@RequestBody Rehearsal rehearsal) {
        return rehearsalService.create(rehearsal);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public Rehearsal update(@PathVariable UUID id, @RequestBody Rehearsal rehearsal) {
        return rehearsalService.update(id, rehearsal);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER')")
    public void delete(@PathVariable UUID id) {
        rehearsalService.delete(id);
    }
}
