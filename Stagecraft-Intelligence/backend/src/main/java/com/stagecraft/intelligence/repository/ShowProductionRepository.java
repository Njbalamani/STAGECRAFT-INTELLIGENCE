package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.ShowProduction;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ProductionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ShowProductionRepository extends JpaRepository<ShowProduction, UUID> {
    List<ShowProduction> findAllByOrderByStartDateDesc();

    List<ShowProduction> findByStatusOrderByStartDateAsc(ProductionStatus status);

    long countByStatus(ProductionStatus status);

    long countByStatusIn(Collection<ProductionStatus> statuses);
}
