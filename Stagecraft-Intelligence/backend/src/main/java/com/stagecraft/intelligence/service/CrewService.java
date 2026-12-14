package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.CrewAssignment;
import com.stagecraft.intelligence.domain.entity.CrewMember;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AssignmentStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.CrewRole;
import com.stagecraft.intelligence.repository.CrewAssignmentRepository;
import com.stagecraft.intelligence.repository.CrewMemberRepository;
import com.stagecraft.intelligence.repository.RehearsalRepository;
import com.stagecraft.intelligence.repository.ShowProductionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CrewService {

    private final CrewMemberRepository crewRepository;
    private final CrewAssignmentRepository assignmentRepository;
    private final ShowProductionRepository productionRepository;
    private final RehearsalRepository rehearsalRepository;
    private final RealtimeEventService realtimeEventService;

    @Transactional(readOnly = true)
    public List<CrewMember> crew(String search, CrewRole role) {
        if (search != null && !search.isBlank()) {
            return crewRepository.findByFullNameContainingIgnoreCaseOrderByFullNameAsc(search.trim());
        }
        if (role != null) {
            return crewRepository.findByRoleOrderByFullNameAsc(role);
        }
        return crewRepository.findAllByOrderByFullNameAsc();
    }

    @Transactional
    @Audited(action = "CREATE_CREW_MEMBER", entityType = "CrewMember")
    public CrewMember createCrew(CrewMember member) {
        member.setId(null);
        return crewRepository.save(member);
    }

    @Transactional
    @Audited(action = "UPDATE_CREW_MEMBER", entityType = "CrewMember")
    public CrewMember updateCrew(UUID id, CrewMember payload) {
        CrewMember member = crewRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Crew member", id));
        member.setFullName(payload.getFullName());
        member.setEmail(payload.getEmail());
        member.setPhone(payload.getPhone());
        member.setRole(payload.getRole());
        member.setSkills(payload.getSkills());
        member.setHourlyRate(payload.getHourlyRate());
        member.setActive(payload.isActive());
        member.setAvailabilityJson(payload.getAvailabilityJson());
        member.setCity(payload.getCity());
        member.setAvatarColor(payload.getAvatarColor());
        member.setUnionAffiliation(payload.getUnionAffiliation());
        member.setYearsExperience(payload.getYearsExperience());
        return crewRepository.save(member);
    }

    @Transactional
    @Audited(action = "DELETE_CREW_MEMBER", entityType = "CrewMember")
    public void deleteCrew(UUID id) {
        CrewMember member = crewRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Crew member", id));
        crewRepository.delete(member);
    }

    @Transactional(readOnly = true)
    public List<CrewAssignment> assignments(UUID productionId, UUID crewId, Instant from, Instant to) {
        if (crewId != null) {
            return assignmentRepository.findByCrewMemberIdOrderByShiftStartDesc(crewId);
        }
        if (productionId != null) {
            return assignmentRepository.findByProductionIdOrderByShiftStartAsc(productionId);
        }
        if (from != null && to != null) {
            return assignmentRepository.findByShiftStartBetweenOrderByShiftStartAsc(from, to);
        }
        return assignmentRepository.findAll();
    }

    @Transactional
    @Audited(action = "CREATE_CREW_ASSIGNMENT", entityType = "CrewAssignment")
    public CrewAssignment createAssignment(CrewAssignment assignment) {
        assignment.setId(null);
        validateAssignment(assignment, null);
        CrewAssignment saved = assignmentRepository.save(assignment);
        realtimeEventService.publish(TenantContext.getTenantId(), "CREW_ASSIGNED", Map.of(
                "assignmentId", saved.getId(), "productionId", saved.getProductionId(),
                "crewMemberId", saved.getCrewMemberId(), "task", saved.getTaskTitle()));
        return saved;
    }

    @Transactional
    @Audited(action = "UPDATE_CREW_ASSIGNMENT", entityType = "CrewAssignment")
    public CrewAssignment updateAssignment(UUID id, CrewAssignment payload) {
        CrewAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Crew assignment", id));
        assignment.setCrewMemberId(payload.getCrewMemberId());
        assignment.setProductionId(payload.getProductionId());
        assignment.setRehearsalId(payload.getRehearsalId());
        assignment.setTaskTitle(payload.getTaskTitle());
        assignment.setRole(payload.getRole());
        assignment.setShiftStart(payload.getShiftStart());
        assignment.setShiftEnd(payload.getShiftEnd());
        assignment.setStatus(payload.getStatus());
        assignment.setNotes(payload.getNotes());
        validateAssignment(assignment, id);
        return assignmentRepository.save(assignment);
    }

    @Transactional
    @Audited(action = "COMPLETE_CREW_ASSIGNMENT", entityType = "CrewAssignment")
    public CrewAssignment completeAssignment(UUID id, String actorEmail, String completionNotes) {
        CrewAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Crew assignment", id));
        assignment.setStatus(AssignmentStatus.COMPLETED);
        assignment.setCompletedAt(Instant.now());
        assignment.setApprovedBy(actorEmail);
        assignment.setCompletionNotes(completionNotes);
        CrewAssignment saved = assignmentRepository.save(assignment);
        realtimeEventService.publish(TenantContext.getTenantId(), "ASSIGNMENT_COMPLETED", Map.of(
                "assignmentId", saved.getId(), "task", saved.getTaskTitle()));
        return saved;
    }

    @Transactional
    @Audited(action = "DELETE_CREW_ASSIGNMENT", entityType = "CrewAssignment")
    public void deleteAssignment(UUID id) {
        CrewAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Crew assignment", id));
        assignmentRepository.delete(assignment);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> schedule(Instant from, Instant to) {
        List<CrewAssignment> window = assignmentRepository.findByShiftStartBetweenOrderByShiftStartAsc(from, to);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("from", from);
        result.put("to", to);
        result.put("assignments", window);
        result.put("crew", crewRepository.findAllByOrderByFullNameAsc());
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> stats() {
        return Map.of(
                "crewMembers", crewRepository.count(),
                "activeCrew", crewRepository.countByActiveTrue(),
                "scheduledAssignments", assignmentRepository.countByStatusIn(
                        List.of(AssignmentStatus.ASSIGNED, AssignmentStatus.CONFIRMED)),
                "completedAssignments", assignmentRepository.countByStatusIn(
                        List.of(AssignmentStatus.COMPLETED))
        );
    }

    private void validateAssignment(CrewAssignment assignment, UUID ignoreId) {
        crewRepository.findById(assignment.getCrewMemberId())
                .orElseThrow(() -> NotFoundException.of("Crew member", assignment.getCrewMemberId()));
        productionRepository.findById(assignment.getProductionId())
                .orElseThrow(() -> NotFoundException.of("Production", assignment.getProductionId()));
        if (assignment.getRehearsalId() != null) {
            rehearsalRepository.findById(assignment.getRehearsalId())
                    .orElseThrow(() -> NotFoundException.of("Rehearsal", assignment.getRehearsalId()));
        }
        if (assignment.getShiftStart() == null || assignment.getShiftEnd() == null) {
            throw new IllegalArgumentException("Shift start and end are required");
        }
        if (!assignment.getShiftEnd().isAfter(assignment.getShiftStart())) {
            throw new DomainConflictException("Shift end must be after shift start");
        }
        assignmentRepository
                .findByShiftStartLessThanAndShiftEndGreaterThan(assignment.getShiftEnd(), assignment.getShiftStart())
                .stream()
                .filter(existing -> ignoreId == null || !existing.getId().equals(ignoreId))
                .filter(existing -> existing.getCrewMemberId().equals(assignment.getCrewMemberId()))
                .filter(existing -> existing.getStatus() != AssignmentStatus.CANCELLED)
                .findFirst()
                .ifPresent(conflict -> {
                    throw new DomainConflictException("Crew member is already booked during this shift ("
                            + conflict.getTaskTitle() + ")");
                });
        if (assignment.getStatus() == null) {
            assignment.setStatus(AssignmentStatus.ASSIGNED);
        }
    }
}
