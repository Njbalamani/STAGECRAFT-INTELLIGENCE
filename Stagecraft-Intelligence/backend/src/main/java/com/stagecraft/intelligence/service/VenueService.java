package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.domain.entity.Stage;
import com.stagecraft.intelligence.domain.entity.Venue;
import com.stagecraft.intelligence.repository.StageRepository;
import com.stagecraft.intelligence.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VenueService {

    private final VenueRepository venueRepository;
    private final StageRepository stageRepository;

    @Transactional(readOnly = true)
    public List<Venue> list(String search) {
        if (search == null || search.isBlank()) {
            return venueRepository.findAllByOrderByNameAsc();
        }
        return venueRepository.findByNameContainingIgnoreCaseOrderByNameAsc(search.trim());
    }

    @Transactional(readOnly = true)
    public Venue get(UUID id) {
        return venueRepository.findById(id).orElseThrow(() -> NotFoundException.of("Venue", id));
    }

    @Transactional
    @Audited(action = "CREATE_VENUE", entityType = "Venue")
    public Venue create(Venue venue) {
        venue.setId(null);
        applyDefaults(venue);
        return venueRepository.save(venue);
    }

    @Transactional
    @Audited(action = "UPDATE_VENUE", entityType = "Venue")
    public Venue update(UUID id, Venue payload) {
        Venue venue = get(id);
        venue.setName(payload.getName());
        venue.setCity(payload.getCity());
        venue.setCountry(payload.getCountry());
        venue.setAddress(payload.getAddress());
        venue.setCapacity(payload.getCapacity());
        venue.setVenueType(payload.getVenueType());
        venue.setDescription(payload.getDescription());
        venue.setContactEmail(payload.getContactEmail());
        venue.setTimezone(payload.getTimezone());
        venue.setLatitude(payload.getLatitude());
        venue.setLongitude(payload.getLongitude());
        venue.setDigitalTwinJson(payload.getDigitalTwinJson());
        venue.setThumbnailColor(payload.getThumbnailColor());
        return venueRepository.save(venue);
    }

    @Transactional
    @Audited(action = "DELETE_VENUE", entityType = "Venue")
    public void delete(UUID id) {
        Venue venue = get(id);
        long stages = stageRepository.countByVenueId(id);
        if (stages > 0) {
            throw new DomainConflictException("Cannot delete a venue that still contains stages");
        }
        venueRepository.delete(venue);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> stats(UUID id) {
        Venue venue = get(id);
        List<Stage> stages = stageRepository.findByVenueIdOrderByNameAsc(venue.getId());
        return Map.of(
                "venueId", venue.getId(),
                "stages", stages.size(),
                "capacity", venue.getCapacity() == null ? 0 : venue.getCapacity(),
                "stageList", stages
        );
    }

    private void applyDefaults(Venue venue) {
        if (venue.getVenueType() == null) {
            venue.setVenueType("ARENA");
        }
        if (venue.getTimezone() == null) {
            venue.setTimezone("UTC");
        }
        if (venue.getThumbnailColor() == null) {
            venue.setThumbnailColor("#1a1740");
        }
        if (venue.getDigitalTwinJson() == null) {
            venue.setDigitalTwinJson("{\"zones\":[]}");
        }
    }
}
