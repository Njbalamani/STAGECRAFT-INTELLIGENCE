package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.CrewAssignment;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface CrewAssignmentRepository extends JpaRepository<CrewAssignment, UUID> {
    List<CrewAssignment> findByCrewMemberIdOrderByShiftStartDesc(UUID crewMemberId);

    List<CrewAssignment> findByProductionIdOrderByShiftStartAsc(UUID productionId);

    List<CrewAssignment> findByShiftStartBetweenOrderByShiftStartAsc(Instant from, Instant to);

    List<CrewAssignment> findByShiftStartLessThanAndShiftEndGreaterThan(Instant end, Instant start);

    long countByStatusIn(Collection<AssignmentStatus> statuses);
}
