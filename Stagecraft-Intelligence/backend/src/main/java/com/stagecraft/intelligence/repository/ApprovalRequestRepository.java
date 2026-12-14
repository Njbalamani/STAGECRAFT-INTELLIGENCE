package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.ApprovalRequest;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, UUID> {
    List<ApprovalRequest> findByStatusOrderByCreatedAtDesc(ApprovalStatus status);

    List<ApprovalRequest> findAllByOrderByCreatedAtDesc();

    List<ApprovalRequest> findByEntityTypeAndEntityId(String entityType, UUID entityId);

    long countByStatus(ApprovalStatus status);
}
