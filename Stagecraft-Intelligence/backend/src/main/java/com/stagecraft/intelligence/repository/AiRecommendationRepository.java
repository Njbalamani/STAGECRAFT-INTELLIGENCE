package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.AiRecommendation;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AiRecommendationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AiRecommendationRepository extends JpaRepository<AiRecommendation, UUID> {
    List<AiRecommendation> findAllByOrderByCreatedAtDesc();

    List<AiRecommendation> findByStatusOrderByCreatedAtDesc(AiRecommendationStatus status);

    List<AiRecommendation> findByProductionIdOrderByCreatedAtDesc(UUID productionId);
}
