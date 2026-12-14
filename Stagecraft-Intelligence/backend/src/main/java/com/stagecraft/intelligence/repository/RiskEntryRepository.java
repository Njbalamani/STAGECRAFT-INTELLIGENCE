package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.RiskEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RiskEntryRepository extends JpaRepository<RiskEntry, UUID> {
    List<RiskEntry> findByVenueIdOrderByLikelihoodDesc(UUID venueId);

    List<RiskEntry> findAllByOrderByCreatedAtDesc();
}
