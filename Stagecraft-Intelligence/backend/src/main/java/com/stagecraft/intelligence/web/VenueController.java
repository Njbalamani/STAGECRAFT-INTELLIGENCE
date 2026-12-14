package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.Venue;
import com.stagecraft.intelligence.service.VenueService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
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
import java.util.Map;
import java.util.UUID;

@Tag(name = "Venues")
@RestController
@RequestMapping("/api/venues")
@RequiredArgsConstructor
public class VenueController {

    private final VenueService venueService;

    @GetMapping
    public List<Venue> list(@RequestParam(required = false) String search) {
        return venueService.list(search);
    }

    @GetMapping("/{id}")
    public Venue get(@PathVariable UUID id) {
        return venueService.get(id);
    }

    @GetMapping("/{id}/stats")
    public Map<String, Object> stats(@PathVariable UUID id) {
        return venueService.stats(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public Venue create(@RequestBody Venue venue) {
        if (venue.getName() == null || venue.getName().isBlank()) {
            throw new IllegalArgumentException("Venue name is required");
        }
        return venueService.create(venue);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','TECHNICAL_DIRECTOR')")
    public Venue update(@PathVariable UUID id, @RequestBody Venue venue) {
        return venueService.update(id, venue);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER')")
    public void delete(@PathVariable UUID id) {
        venueService.delete(id);
    }
}
