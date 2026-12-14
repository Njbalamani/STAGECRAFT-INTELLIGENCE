package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.ApprovalRequest;
import com.stagecraft.intelligence.domain.entity.ProductionTimeline;
import com.stagecraft.intelligence.domain.entity.ProductionBudget;
import com.stagecraft.intelligence.domain.entity.SafetyInspection;
import com.stagecraft.intelligence.domain.entity.ShowProduction;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ApprovalStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.TimelineStatus;
import com.stagecraft.intelligence.repository.ApprovalRequestRepository;
import com.stagecraft.intelligence.repository.ProductionBudgetRepository;
import com.stagecraft.intelligence.repository.ProductionTimelineRepository;
import com.stagecraft.intelligence.repository.SafetyInspectionRepository;
import com.stagecraft.intelligence.repository.ShowProductionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final ApprovalRequestRepository approvalRepository;
    private final ProductionTimelineRepository timelineRepository;
    private final ProductionBudgetRepository budgetRepository;
    private final SafetyInspectionRepository inspectionRepository;
    private final ShowProductionRepository productionRepository;
    private final RealtimeEventService realtimeEventService;

    @Transactional(readOnly = true)
    public List<ApprovalRequest> list(ApprovalStatus status) {
        return status == null
                ? approvalRepository.findAllByOrderByCreatedAtDesc()
                : approvalRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional(readOnly = true)
    public ApprovalRequest get(UUID id) {
        return approvalRepository.findById(id).orElseThrow(() -> NotFoundException.of("Approval", id));
    }

    @Transactional
    @Audited(action = "REQUEST_APPROVAL", entityType = "ApprovalRequest")
    public ApprovalRequest create(ApprovalRequest request) {
        request.setId(null);
        if (request.getStatus() == null) {
            request.setStatus(ApprovalStatus.PENDING);
        }
        return approvalRepository.save(request);
    }

    @Transactional
    @Audited(action = "DECIDE_APPROVAL", entityType = "ApprovalRequest")
    public ApprovalRequest decide(UUID id, boolean approved, String comment, String actorEmail) {
        ApprovalRequest request = get(id);
        if (request.getStatus() != ApprovalStatus.PENDING) {
            throw new DomainConflictException("This approval has already been decided");
        }
        request.setStatus(approved ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        request.setDecidedBy(actorEmail);
        request.setComment(comment);
        request.setDecidedAt(Instant.now());
        ApprovalRequest saved = approvalRepository.save(request);
        applySideEffects(saved, approved);
        realtimeEventService.publish(TenantContext.getTenantId(), "APPROVAL_DECIDED", Map.of(
                "approvalId", saved.getId(),
                "type", saved.getType().name(),
                "status", saved.getStatus().name(),
                "title", saved.getTitle()));
        return saved;
    }

    private void applySideEffects(ApprovalRequest approval, boolean approved) {
        String entityType = approval.getEntityType();
        if (entityType == null) {
            return;
        }
        switch (entityType) {
            case "ProductionTimeline" -> timelineRepository.findById(approval.getEntityId()).ifPresent(timeline -> {
                timeline.setStatus(approved ? TimelineStatus.APPROVED : TimelineStatus.IN_REVIEW);
                if (approved) {
                    timeline.setApprovedBy(approval.getDecidedBy());
                    timeline.setApprovedAt(Instant.now());
                }
                timelineRepository.save(timeline);
            });
            case "ProductionBudget" -> budgetRepository.findById(approval.getEntityId()).ifPresent(budget -> {
                budget.setStatus(approved
                        ? com.stagecraft.intelligence.domain.enums.DomainEnums.BudgetStatus.APPROVED
                        : com.stagecraft.intelligence.domain.enums.DomainEnums.BudgetStatus.REVISED);
                budget.setApprovedBy(approved ? approval.getDecidedBy() : null);
                budgetRepository.save(budget);
            });
            case "SafetyInspection" -> inspectionRepository.findById(approval.getEntityId()).ifPresent(inspection -> {
                if (approved) {
                    inspection.setApprovedBy(approval.getDecidedBy());
                    inspection.setApprovedAt(Instant.now());
                }
                inspectionRepository.save(inspection);
            });
            case "ShowProduction" -> productionRepository.findById(approval.getEntityId()).ifPresent(production -> {
                if (approved) {
                    production.setStatus(com.stagecraft.intelligence.domain.enums.DomainEnums.ProductionStatus.APPROVED);
                }
                productionRepository.save(production);
            });
            default -> {
            }
        }
    }
}
