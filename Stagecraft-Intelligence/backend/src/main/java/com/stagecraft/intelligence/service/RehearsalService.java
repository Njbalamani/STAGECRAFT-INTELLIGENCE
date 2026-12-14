package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.domain.entity.Rehearsal;
import com.stagecraft.intelligence.domain.enums.DomainEnums.RehearsalStatus;
import com.stagecraft.intelligence.repository.CrewMemberRepository;
import com.stagecraft.intelligence.repository.ProductionTimelineRepository;
import com.stagecraft.intelligence.repository.RehearsalRepository;
import com.stagecraft.intelligence.repository.ShowProductionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RehearsalService {

    private final RehearsalRepository rehearsalRepository;
    private final ShowProductionRepository productionRepository;
    private final ProductionTimelineRepository timelineRepository;
    private final CrewMemberRepository crewMemberRepository;

    @Transactional(readOnly = true)
    public List<Rehearsal> list(UUID productionId, boolean upcomingOnly) {
        if (productionId != null) {
            return rehearsalRepository.findByProductionIdOrderByStartTimeAsc(productionId);
        }
        if (upcomingOnly) {
            return rehearsalRepository.findByStartTimeAfterOrderByStartTimeAsc(Instant.now().minus(2, ChronoUnit.HOURS));
        }
        return rehearsalRepository.findAll();
    }

    @Transactional
    @Audited(action = "CREATE_REHEARSAL", entityType = "Rehearsal")
    public Rehearsal create(Rehearsal rehearsal) {
        rehearsal.setId(null);
        validate(rehearsal);
        return rehearsalRepository.save(rehearsal);
    }

    @Transactional
    @Audited(action = "UPDATE_REHEARSAL", entityType = "Rehearsal")
    public Rehearsal update(UUID id, Rehearsal payload) {
        Rehearsal rehearsal = rehearsalRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Rehearsal", id));
        rehearsal.setProductionId(payload.getProductionId());
        rehearsal.setTimelineId(payload.getTimelineId());
        rehearsal.setTitle(payload.getTitle());
        rehearsal.setStartTime(payload.getStartTime());
        rehearsal.setEndTime(payload.getEndTime());
        rehearsal.setLocation(payload.getLocation());
        rehearsal.setStatus(payload.getStatus());
        rehearsal.setLeadCrewId(payload.getLeadCrewId());
        rehearsal.setAgenda(payload.getAgenda());
        rehearsal.setNotes(payload.getNotes());
        validate(rehearsal);
        return rehearsalRepository.save(rehearsal);
    }

    @Transactional
    @Audited(action = "DELETE_REHEARSAL", entityType = "Rehearsal")
    public void delete(UUID id) {
        Rehearsal rehearsal = rehearsalRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Rehearsal", id));
        rehearsalRepository.delete(rehearsal);
    }

    private void validate(Rehearsal rehearsal) {
        productionRepository.findById(rehearsal.getProductionId())
                .orElseThrow(() -> NotFoundException.of("Production", rehearsal.getProductionId()));
        if (rehearsal.getTimelineId() != null) {
            timelineRepository.findById(rehearsal.getTimelineId())
                    .orElseThrow(() -> NotFoundException.of("Timeline", rehearsal.getTimelineId()));
        }
        if (rehearsal.getLeadCrewId() != null) {
            crewMemberRepository.findById(rehearsal.getLeadCrewId())
                    .orElseThrow(() -> NotFoundException.of("Crew member", rehearsal.getLeadCrewId()));
        }
        if (rehearsal.getStartTime() == null || rehearsal.getEndTime() == null) {
            throw new IllegalArgumentException("Rehearsal start and end times are required");
        }
        if (!rehearsal.getEndTime().isAfter(rehearsal.getStartTime())) {
            throw new DomainConflictException("Rehearsal end time must be after the start time");
        }
        if (rehearsal.getStatus() == null) {
            rehearsal.setStatus(RehearsalStatus.SCHEDULED);
        }
    }
}
