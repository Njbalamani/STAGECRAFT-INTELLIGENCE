package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.ProductionBudget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductionBudgetRepository extends JpaRepository<ProductionBudget, UUID> {
    List<ProductionBudget> findByProductionIdOrderByRevisionDesc(UUID productionId);

    Optional<ProductionBudget> findFirstByProductionIdOrderByRevisionDesc(UUID productionId);

    List<ProductionBudget> findAllByOrderByCreatedAtDesc();
}
