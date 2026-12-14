package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.Rehearsal;
import com.stagecraft.intelligence.domain.enums.DomainEnums.RehearsalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface RehearsalRepository extends JpaRepository<Rehearsal, UUID> {
    List<Rehearsal> findByProductionIdOrderByStartTimeAsc(UUID productionId);

    List<Rehearsal> findByStartTimeBetweenOrderByStartTimeAsc(Instant from, Instant to);

    List<Rehearsal> findByStartTimeAfterOrderByStartTimeAsc(Instant from);

    long countByStatus(RehearsalStatus status);
}
