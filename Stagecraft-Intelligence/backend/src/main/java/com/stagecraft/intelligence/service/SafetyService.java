package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.domain.entity.IncidentRecord;
import com.stagecraft.intelligence.domain.entity.RiskEntry;
import com.stagecraft.intelligence.domain.entity.SafetyInspection;
import com.stagecraft.intelligence.domain.enums.DomainEnums.IncidentSeverity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.IncidentStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.InspectionStatus;
import com.stagecraft.intelligence.repository.IncidentRecordRepository;
import com.stagecraft.intelligence.repository.ProductionBudgetRepository;
import com.stagecraft.intelligence.repository.RiskEntryRepository;
import com.stagecraft.intelligence.repository.SafetyInspectionRepository;
import com.stagecraft.intelligence.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SafetyService {

    private final SafetyInspectionRepository inspectionRepository;
    private final IncidentRecordRepository incidentRepository;
    private final RiskEntryRepository riskRepository;
    private final VenueRepository venueRepository;

    @Transactional(readOnly = true)
    public List<SafetyInspection> inspections(UUID venueId) {
        return venueId == null
                ? inspectionRepository.findAllByOrderByScheduledAtDesc()
                : inspectionRepository.findByVenueIdOrderByScheduledAtDesc(venueId);
    }

    @Transactional
    @Audited(action = "SCHEDULE_INSPECTION", entityType = "SafetyInspection")
    public SafetyInspection createInspection(SafetyInspection inspection) {
        inspection.setId(null);
        venueRepository.findById(inspection.getVenueId())
                .orElseThrow(() -> NotFoundException.of("Venue", inspection.getVenueId()));
        return inspectionRepository.save(inspection);
    }

    @Transactional
    @Audited(action = "UPDATE_INSPECTION", entityType = "SafetyInspection")
    public SafetyInspection updateInspection(UUID id, SafetyInspection payload) {
        SafetyInspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Inspection", id));
        inspection.setInspectionType(payload.getInspectionType());
        inspection.setScheduledAt(payload.getScheduledAt());
        inspection.setCompletedAt(payload.getCompletedAt());
        inspection.setInspectorName(payload.getInspectorName());
        inspection.setStatus(payload.getStatus());
        inspection.setFindings(payload.getFindings());
        inspection.setRiskLevel(payload.getRiskLevel());
        inspection.setChecklistJson(payload.getChecklistJson());
        inspection.setCertificateRef(payload.getCertificateRef());
        inspection.setReviewedBy(payload.getReviewedBy());
        return inspectionRepository.save(inspection);
    }

    @Transactional
    @Audited(action = "APPROVE_INSPECTION", entityType = "SafetyInspection")
    public SafetyInspection approveInspection(UUID id, String actorEmail) {
        SafetyInspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Inspection", id));
        if (inspection.getStatus() == InspectionStatus.FAILED) {
            throw new DomainConflictException("Failed inspections must be remediated before approval");
        }
        inspection.setApprovedBy(actorEmail);
        inspection.setApprovedAt(Instant.now());
        return inspectionRepository.save(inspection);
    }

    @Transactional(readOnly = true)
    public List<IncidentRecord> incidents(UUID venueId) {
        return venueId == null
                ? incidentRepository.findAllByOrderByOccurredAtDesc()
                : incidentRepository.findByVenueIdOrderByOccurredAtDesc(venueId);
    }

    @Transactional
    @Audited(action = "REPORT_INCIDENT", entityType = "IncidentRecord")
    public IncidentRecord createIncident(IncidentRecord incident) {
        incident.setId(null);
        venueRepository.findById(incident.getVenueId())
                .orElseThrow(() -> NotFoundException.of("Venue", incident.getVenueId()));
        if (incident.getOccurredAt() == null) {
            incident.setOccurredAt(Instant.now());
        }
        return incidentRepository.save(incident);
    }

    @Transactional
    @Audited(action = "UPDATE_INCIDENT", entityType = "IncidentRecord")
    public IncidentRecord updateIncident(UUID id, IncidentRecord payload) {
        IncidentRecord incident = incidentRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Incident", id));
        incident.setSeverity(payload.getSeverity());
        incident.setCategory(payload.getCategory());
        incident.setDescription(payload.getDescription());
        incident.setActionsTaken(payload.getActionsTaken());
        incident.setStatus(payload.getStatus());
        incident.setResolutionNotes(payload.getResolutionNotes());
        incident.setAssignedTo(payload.getAssignedTo());
        incident.setLocationDetail(payload.getLocationDetail());
        if (payload.getStatus() == IncidentStatus.CLOSED) {
            incident.setClosedAt(Instant.now());
        }
        return incidentRepository.save(incident);
    }

    @Transactional(readOnly = true)
    public List<RiskEntry> risks(UUID venueId) {
        return venueId == null
                ? riskRepository.findAllByOrderByCreatedAtDesc()
                : riskRepository.findByVenueIdOrderByLikelihoodDesc(venueId);
    }

    @Transactional
    @Audited(action = "CREATE_RISK", entityType = "RiskEntry")
    public RiskEntry createRisk(RiskEntry risk) {
        risk.setId(null);
        venueRepository.findById(risk.getVenueId())
                .orElseThrow(() -> NotFoundException.of("Venue", risk.getVenueId()));
        return riskRepository.save(risk);
    }

    @Transactional
    @Audited(action = "UPDATE_RISK", entityType = "RiskEntry")
    public RiskEntry updateRisk(UUID id, RiskEntry payload) {
        RiskEntry risk = riskRepository.findById(id).orElseThrow(() -> NotFoundException.of("Risk", id));
        risk.setHazard(payload.getHazard());
        risk.setCategory(payload.getCategory());
        risk.setLikelihood(payload.getLikelihood());
        risk.setImpact(payload.getImpact());
        risk.setMitigation(payload.getMitigation());
        risk.setOwner(payload.getOwner());
        risk.setStatus(payload.getStatus());
        risk.setReviewDate(payload.getReviewDate());
        risk.setResidualNotes(payload.getResidualNotes());
        return riskRepository.save(risk);
    }

    @Transactional
    @Audited(action = "DELETE_RISK", entityType = "RiskEntry")
    public void deleteRisk(UUID id) {
        riskRepository.delete(riskRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Risk", id)));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> stats() {
        long openIncidents = incidentRepository.countByStatusIn(
                List.of(IncidentStatus.OPEN, IncidentStatus.INVESTIGATING));
        long highSeverity = incidentRepository.findAllByOrderByOccurredAtDesc().stream()
                .filter(i -> i.getSeverity() == IncidentSeverity.HIGH || i.getSeverity() == IncidentSeverity.CRITICAL)
                .filter(i -> i.getStatus() != IncidentStatus.CLOSED)
                .count();
        long pendingInspections = inspectionRepository.countByStatusIn(
                List.of(InspectionStatus.SCHEDULED, InspectionStatus.IN_PROGRESS));
        List<RiskEntry> risks = riskRepository.findAllByOrderByCreatedAtDesc();
        long criticalRisks = risks.stream().filter(r -> r.getResidualScore() >= 15).count();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("openIncidents", openIncidents);
        result.put("highSeverityIncidents", highSeverity);
        result.put("pendingInspections", pendingInspections);
        result.put("criticalRisks", criticalRisks);
        result.put("totalRisks", risks.size());
        result.put("complianceNote",
                "Records support internal tracking only and do not replace professional venue safety assessments "
                        + "or emergency procedures.");
        return result;
    }
}
