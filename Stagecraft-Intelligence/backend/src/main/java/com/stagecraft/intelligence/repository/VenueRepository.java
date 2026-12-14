package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VenueRepository extends JpaRepository<Venue, UUID> {
    List<Venue> findAllByOrderByNameAsc();

    List<Venue> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
}
