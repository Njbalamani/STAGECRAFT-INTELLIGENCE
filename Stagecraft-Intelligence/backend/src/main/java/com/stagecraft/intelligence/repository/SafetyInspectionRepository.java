package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.SafetyInspection;
import com.stagecraft.intelligence.domain.enums.DomainEnums.InspectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface SafetyInspectionRepository extends JpaRepository<SafetyInspection, UUID> {
    List<SafetyInspection> findByVenueIdOrderByScheduledAtDesc(UUID venueId);

    List<SafetyInspection> findAllByOrderByScheduledAtDesc();

    long countByStatusIn(Collection<InspectionStatus> statuses);
}
