package com.stagecraft.intelligence.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stagecraft.intelligence.common.AiUnavailableException;
import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.domain.entity.AiRecommendation;
import com.stagecraft.intelligence.domain.entity.CrewAssignment;
import com.stagecraft.intelligence.domain.entity.EquipmentAsset;
import com.stagecraft.intelligence.domain.entity.LightingCue;
import com.stagecraft.intelligence.domain.entity.MaintenanceRecord;
import com.stagecraft.intelligence.domain.entity.ProductionBudget;
import com.stagecraft.intelligence.domain.entity.ProductionScene;
import com.stagecraft.intelligence.domain.entity.ProductionTimeline;
import com.stagecraft.intelligence.domain.entity.Rehearsal;
import com.stagecraft.intelligence.domain.entity.ShowProduction;
import com.stagecraft.intelligence.domain.entity.Stage;
import com.stagecraft.intelligence.domain.entity.Venue;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AiRecommendationStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MaintenanceType;
import com.stagecraft.intelligence.repository.AiRecommendationRepository;
import com.stagecraft.intelligence.repository.CrewAssignmentRepository;
import com.stagecraft.intelligence.repository.EquipmentAssetRepository;
import com.stagecraft.intelligence.repository.LightingCueRepository;
import com.stagecraft.intelligence.repository.MaintenanceRecordRepository;
import com.stagecraft.intelligence.repository.ProductionBudgetRepository;
import com.stagecraft.intelligence.repository.ProductionSceneRepository;
import com.stagecraft.intelligence.repository.ProductionTimelineRepository;
import com.stagecraft.intelligence.repository.RehearsalRepository;
import com.stagecraft.intelligence.repository.ShowProductionRepository;
import com.stagecraft.intelligence.repository.StageRepository;
import com.stagecraft.intelligence.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AiAssistantService {

    private final AiServiceClient aiClient;
    private final ObjectMapper objectMapper;
    private final ShowProductionRepository productionRepository;
    private final ProductionTimelineRepository timelineRepository;
    private final ProductionSceneRepository sceneRepository;
    private final ProductionBudgetRepository budgetRepository;
    private final LightingCueRepository cueRepository;
    private final RehearsalRepository rehearsalRepository;
    private final CrewAssignmentRepository assignmentRepository;
    private final EquipmentAssetRepository equipmentRepository;
    private final MaintenanceRecordRepository maintenanceRepository;
    private final VenueRepository venueRepository;
    private final StageRepository stageRepository;
    private final AiRecommendationRepository recommendationRepository;

    public Map<String, Object> summarize(Map<String, Object> body) {
        return aiClient.post("/api/summarize", body);
    }

    public Map<String, Object> models() {
        return aiClient.get("/api/models");
    }

    public Map<String, Object> health() {
        return aiClient.health();
    }

    public Map<String, Object> forecast(UUID productionId) {
        ShowProduction production = production(productionId);
        ProductionTimeline timeline = timelineRepository.findFirstByProductionIdOrderByRevisionDesc(productionId).orElse(null);
        List<ProductionScene> scenes = timeline == null ? List.of()
                : sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timeline.getId());
        Venue venue = production.getVenueId() == null ? null
                : venueRepository.findById(production.getVenueId()).orElse(null);
        int durationSeconds = scenes.stream()
                .mapToInt(s -> s.getStartOffsetSeconds() + s.getDurationSeconds()).max().orElse(7200);
        long equipmentUnits = equipmentRepository.count();
        long crew = assignmentRepository.findByProductionIdOrderByShiftStartAsc(productionId).size();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("production_type", venue == null ? "ARENA" : venue.getVenueType());
        payload.put("audience_size", venue == null || venue.getCapacity() == null ? 2500 : venue.getCapacity());
        payload.put("duration_hours", Math.max(0.5, durationSeconds / 3600.0));
        payload.put("scene_count", scenes.size());
        payload.put("venue_capacity", venue == null || venue.getCapacity() == null ? 2500 : venue.getCapacity());
        payload.put("equipment_units", equipmentUnits);
        payload.put("crew_size", Math.max(1, crew));
        payload.put("complexity", scenes.size() > 10 ? "high" : scenes.size() > 5 ? "medium" : "low");

        Map<String, Object> result = new LinkedHashMap<>(aiClient.post("/api/forecast", payload));
        result.put("productionId", productionId);
        result.put("productionName", production.getName());
        result.put("context", Map.of(
                "scenes", scenes.size(),
                "durationHours", Math.round(durationSeconds / 360.0) / 10.0,
                "audience", payload.get("audience_size"),
                "crewAssigned", crew));
        return result;
    }

    public Map<String, Object> conflicts(UUID productionId) {
        ShowProduction production = production(productionId);
        ProductionTimeline timeline = timelineRepository.findFirstByProductionIdOrderByRevisionDesc(productionId).orElse(null);
        List<ProductionScene> scenes = timeline == null ? List.of()
                : sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timeline.getId());
        Instant base = timeline != null && timeline.getStartAt() != null ? timeline.getStartAt()
                : (production.getStartDate() == null ? Instant.now()
                : production.getStartDate().atStartOfDay().toInstant(java.time.ZoneOffset.UTC));

        List<Map<String, Object>> items = new ArrayList<>();
        for (ProductionScene scene : scenes) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", scene.getId().toString());
            item.put("label", "Scene: " + scene.getName());
            item.put("start", base.plusSeconds(scene.getStartOffsetSeconds()).toString());
            item.put("end", base.plusSeconds(scene.getStartOffsetSeconds() + scene.getDurationSeconds()).toString());
            item.put("resource", "stage");
            items.add(item);
        }
        List<Rehearsal> rehearsals = rehearsalRepository.findByProductionIdOrderByStartTimeAsc(productionId);
        for (Rehearsal rehearsal : rehearsals) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", rehearsal.getId().toString());
            item.put("label", "Rehearsal: " + rehearsal.getTitle());
            item.put("start", rehearsal.getStartTime().toString());
            item.put("end", rehearsal.getEndTime().toString());
            item.put("resource", "venue");
            items.add(item);
        }
        List<CrewAssignment> assignments = assignmentRepository.findByProductionIdOrderByShiftStartAsc(productionId);
        for (CrewAssignment assignment : assignments) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", assignment.getId().toString());
            item.put("label", "Crew: " + assignment.getTaskTitle());
            item.put("start", assignment.getShiftStart().toString());
            item.put("end", assignment.getShiftEnd().toString());
            item.put("resource", "crew:" + assignment.getCrewMemberId());
            items.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>(aiClient.post("/api/conflicts", Map.of("items", items)));
        result.put("productionId", productionId);
        result.put("productionName", production.getName());
        result.put("itemCount", items.size());
        return result;
    }

    public Map<String, Object> cost(UUID productionId) {
        ShowProduction production = production(productionId);
        ProductionTimeline timeline = timelineRepository.findFirstByProductionIdOrderByRevisionDesc(productionId).orElse(null);
        List<ProductionScene> scenes = timeline == null ? List.of()
                : sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timeline.getId());
        Venue venue = production.getVenueId() == null ? null
                : venueRepository.findById(production.getVenueId()).orElse(null);
        int durationSeconds = scenes.stream()
                .mapToInt(s -> s.getStartOffsetSeconds() + s.getDurationSeconds()).max().orElse(7200);
        long crew = assignmentRepository.findByProductionIdOrderByShiftStartAsc(productionId).size();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("production_type", venue == null ? "ARENA" : venue.getVenueType());
        payload.put("audience_size", venue == null || venue.getCapacity() == null ? 2500 : venue.getCapacity());
        payload.put("duration_hours", Math.max(0.5, durationSeconds / 3600.0));
        payload.put("scene_count", scenes.size());
        payload.put("equipment_units", equipmentRepository.count());
        payload.put("crew_size", Math.max(1, crew));
        payload.put("venue_tier", venue == null ? 2 : (venue.getCapacity() != null && venue.getCapacity() > 12000 ? 3 : 2));
        payload.put("complexity", scenes.size() > 10 ? "high" : scenes.size() > 5 ? "medium" : "low");

        Map<String, Object> result = new LinkedHashMap<>(aiClient.post("/api/cost", payload));
        result.put("productionId", productionId);
        result.put("productionName", production.getName());
        budgetRepository.findFirstByProductionIdOrderByRevisionDesc(productionId).ifPresent(budget -> {
            result.put("plannedBudget", budget.getPlannedEquipment()
                    .add(budget.getPlannedCrew())
                    .add(budget.getPlannedVendor())
                    .add(budget.getPlannedOther()));
        });
        return result;
    }

    public Map<String, Object> maintenanceRisk(UUID equipmentId) {
        EquipmentAsset asset = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> NotFoundException.of("Equipment", equipmentId));
        List<MaintenanceRecord> records = maintenanceRepository.findByEquipmentIdOrderByPerformedAtDesc(equipmentId);
        long failures = records.stream().filter(r -> r.getType() == MaintenanceType.REPAIR).count();
        double ageYears = asset.getPurchaseDate() == null
                ? 3.0 : ChronoUnit.DAYS.between(asset.getPurchaseDate(), LocalDate.now()) / 365.0;
        long lastServiceDays = asset.getLastServicedAt() == null
                ? 365 : Duration.between(asset.getLastServicedAt(), Instant.now()).toDays();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("asset_age_years", Math.max(0, Math.round(ageYears * 10) / 10.0));
        payload.put("hours_used", 2400 + failures * 380);
        payload.put("failures", failures);
        payload.put("last_service_days", Math.max(0, lastServiceDays));
        payload.put("category", asset.getCategory().name());
        payload.put("condition", asset.getCondition().name());
        payload.put("maintenance_records", records.size());

        Map<String, Object> result = new LinkedHashMap<>(aiClient.post("/api/maintenance-risk", payload));
        result.put("equipmentId", equipmentId);
        result.put("equipmentName", asset.getName());
        result.put("equipmentStatus", asset.getStatus());
        result.put("equipmentCondition", asset.getCondition());
        result.put("recentMaintenance", records.stream().limit(5).map(r -> Map.of(
                "type", r.getType().name(),
                "status", r.getStatus().name(),
                "performedAt", r.getPerformedAt() == null ? "" : r.getPerformedAt().toString()
        )).toList());
        return result;
    }

    public Map<String, Object> report(UUID productionId) {
        ShowProduction production = production(productionId);
        ProductionTimeline timeline = timelineRepository.findFirstByProductionIdOrderByRevisionDesc(productionId).orElse(null);
        List<ProductionScene> scenes = timeline == null ? List.of()
                : sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timeline.getId());
        List<LightingCue> cues = cueRepository.findByProductionIdOrderByCueNumberAsc(productionId);
        ProductionBudget budget = budgetRepository.findFirstByProductionIdOrderByRevisionDesc(productionId).orElse(null);
        Map<String, Object> budgetAnalysis = budget == null ? Map.of() : analysisSafe(budget);
        Venue venue = production.getVenueId() == null ? null
                : venueRepository.findById(production.getVenueId()).orElse(null);
        Stage stage = production.getStageId() == null ? null
                : stageRepository.findById(production.getStageId()).orElse(null);

        StringBuilder brief = new StringBuilder();
        brief.append("PRODUCTION TECHNICAL BRIEF\n");
        brief.append("Production: ").append(production.getName()).append("\n");
        brief.append("Status: ").append(production.getStatus()).append("\n");
        brief.append("Venue: ").append(venue == null ? "unassigned" : venue.getName()).append("\n");
        brief.append("Stage: ").append(stage == null ? "unassigned" : stage.getName()).append("\n");
        brief.append("Dates: ").append(production.getStartDate()).append(" to ").append(production.getEndDate()).append("\n");
        brief.append("Scenes: ").append(scenes.size()).append("\n");
        for (ProductionScene scene : scenes) {
            brief.append("- ").append(scene.getName()).append(" (").append(scene.getSceneType())
                    .append(", ").append(scene.getDurationSeconds()).append("s)")
                    .append(scene.getNotes() == null ? "" : ": " + scene.getNotes()).append("\n");
        }
        brief.append("Lighting cues: ").append(cues.size())
                .append(", approved: ").append(cues.stream().filter(LightingCue::isApproved).count()).append("\n");
        if (budget != null) {
            brief.append("Budget status: ").append(budget.getStatus()).append(", version ").append(budget.getRevision()).append("\n");
        }

        Map<String, Object> report = new LinkedHashMap<>();
        boolean aiAvailable = true;
        try {
            Map<String, Object> summary = aiClient.post("/api/summarize",
                    Map.of("text", brief.toString(), "max_sentences", 7));
            report.putAll(summary);
        } catch (AiUnavailableException ex) {
            aiAvailable = false;
            report.put("summary", "AI summarization is currently offline. Local production snapshot generated from live platform records.");
            report.put("key_points", List.of(
                    "Production has " + scenes.size() + " scenes and " + cues.size() + " lighting cues",
                    cues.stream().filter(c -> !c.isApproved()).count() + " cues pending technical approval",
                    budget == null ? "No budget recorded" : "Budget currently " + budget.getStatus()));
            report.put("method", "local-fallback");
        }
        report.put("ai_available", aiAvailable);
        report.put("productionId", productionId);
        report.put("productionName", production.getName());
        report.put("generatedAt", Instant.now().toString());
        report.put("budgetAnalysis", budgetAnalysis);
        report.put("sceneCount", scenes.size());
        report.put("cueCount", cues.size());
        report.put("disclaimer", "AI output is advisory. Human approval is required before production decisions.");
        return report;
    }

    @Transactional
    @Audited(action = "SAVE_AI_RECOMMENDATION", entityType = "AiRecommendation")
    public AiRecommendation saveRecommendation(Map<String, Object> body, String actorEmail) {
        AiRecommendation recommendation = new AiRecommendation();
        if (body.get("productionId") != null && !String.valueOf(body.get("productionId")).isBlank()) {
            recommendation.setProductionId(UUID.fromString(String.valueOf(body.get("productionId"))));
        }
        recommendation.setKind(String.valueOf(body.getOrDefault("kind", "GENERAL")));
        recommendation.setPrompt(body.get("prompt") == null ? null : String.valueOf(body.get("prompt")));
        recommendation.setRationale(body.get("rationale") == null ? null : String.valueOf(body.get("rationale")));
        recommendation.setModelName(body.get("modelName") == null ? null : String.valueOf(body.get("modelName")));
        if (body.get("confidence") instanceof Number number) {
            recommendation.setConfidence(number.doubleValue());
        }
        try {
            recommendation.setRecommendationJson(objectMapper.writeValueAsString(body.get("recommendation")));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Recommendation payload could not be serialized");
        }
        recommendation.setRequestedBy(actorEmail);
        return recommendationRepository.save(recommendation);
    }

    @Transactional(readOnly = true)
    public List<AiRecommendation> recommendations(AiRecommendationStatus status) {
        return status == null
                ? recommendationRepository.findAllByOrderByCreatedAtDesc()
                : recommendationRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional
    @Audited(action = "DECIDE_AI_RECOMMENDATION", entityType = "AiRecommendation")
    public AiRecommendation decideRecommendation(UUID id, boolean approved, String comment, String actorEmail) {
        AiRecommendation recommendation = recommendationRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("AI recommendation", id));
        recommendation.setStatus(approved ? AiRecommendationStatus.APPROVED : AiRecommendationStatus.REJECTED);
        recommendation.setDecidedBy(actorEmail);
        recommendation.setDecisionComment(comment);
        recommendation.setDecidedAt(Instant.now());
        return recommendationRepository.save(recommendation);
    }

    private ShowProduction production(UUID id) {
        return productionRepository.findById(id).orElseThrow(() -> NotFoundException.of("Production", id));
    }

    private Map<String, Object> analysisSafe(ProductionBudget budget) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("status", budget.getStatus());
        map.put("version", budget.getRevision());
        map.put("plannedEquipment", budget.getPlannedEquipment());
        map.put("plannedCrew", budget.getPlannedCrew());
        map.put("plannedVendor", budget.getPlannedVendor());
        map.put("plannedOther", budget.getPlannedOther());
        map.put("actualEquipment", budget.getActualEquipment());
        map.put("actualCrew", budget.getActualCrew());
        map.put("actualVendor", budget.getActualVendor());
        map.put("actualOther", budget.getActualOther());
        return map;
    }

    private Instant earlier(Instant a, Instant b) {
        return a.isBefore(b) ? a : b;
    }
}
