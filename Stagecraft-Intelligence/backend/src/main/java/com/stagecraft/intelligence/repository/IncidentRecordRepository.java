package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.IncidentRecord;
import com.stagecraft.intelligence.domain.enums.DomainEnums.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface IncidentRecordRepository extends JpaRepository<IncidentRecord, UUID> {
    List<IncidentRecord> findByVenueIdOrderByOccurredAtDesc(UUID venueId);

    List<IncidentRecord> findAllByOrderByOccurredAtDesc();

    long countByStatusIn(Collection<IncidentStatus> statuses);
}
