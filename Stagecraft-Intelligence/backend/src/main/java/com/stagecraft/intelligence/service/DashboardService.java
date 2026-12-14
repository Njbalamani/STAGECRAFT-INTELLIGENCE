package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.domain.entity.AuditLog;
import com.stagecraft.intelligence.domain.entity.LightingCue;
import com.stagecraft.intelligence.domain.entity.ProductionBudget;
import com.stagecraft.intelligence.domain.entity.ProductionScene;
import com.stagecraft.intelligence.domain.entity.ProductionTimeline;
import com.stagecraft.intelligence.domain.entity.Rehearsal;
import com.stagecraft.intelligence.domain.entity.ShowProduction;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ApprovalStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ProductionStatus;
import com.stagecraft.intelligence.repository.ApprovalRequestRepository;
import com.stagecraft.intelligence.repository.AiRecommendationRepository;
import com.stagecraft.intelligence.repository.AuditLogRepository;
import com.stagecraft.intelligence.repository.CrewMemberRepository;
import com.stagecraft.intelligence.repository.LightingCueRepository;
import com.stagecraft.intelligence.repository.ProductionBudgetRepository;
import com.stagecraft.intelligence.repository.ProductionSceneRepository;
import com.stagecraft.intelligence.repository.ProductionTimelineRepository;
import com.stagecraft.intelligence.repository.RehearsalRepository;
import com.stagecraft.intelligence.repository.ShowProductionRepository;
import com.stagecraft.intelligence.repository.StageRepository;
import com.stagecraft.intelligence.repository.VenueRepository;
import com.stagecraft.intelligence.common.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ShowProductionRepository productionRepository;
    private final ProductionTimelineRepository timelineRepository;
    private final ProductionSceneRepository sceneRepository;
    private final ProductionBudgetRepository budgetRepository;
    private final LightingCueRepository cueRepository;
    private final RehearsalRepository rehearsalRepository;
    private final CrewMemberRepository crewRepository;
    private final VenueRepository venueRepository;
    private final StageRepository stageRepository;
    private final AuditLogRepository auditLogRepository;
    private final ApprovalRequestRepository approvalRepository;
    private final AiRecommendationRepository aiRecommendationRepository;
    private final EquipmentService equipmentService;
    private final SafetyService safetyService;
    private final BudgetService budgetService;
    private final CrewService crewService;

    @Transactional(readOnly = true)
    public Map<String, Object> snapshot() {
        List<ShowProduction> productions = productionRepository.findAllByOrderByStartDateDesc();
        List<ProductionStatus> activeStatuses = List.of(ProductionStatus.PLANNING,
                ProductionStatus.REHEARSAL, ProductionStatus.APPROVED, ProductionStatus.LIVE);
        long activeProductions = productions.stream()
                .filter(p -> activeStatuses.contains(p.getStatus())).count();
        long upcomingShows = productions.stream()
                .filter(p -> p.getStartDate() != null && !p.getStartDate().isBefore(LocalDate.now()))
                .filter(p -> p.getStatus() != ProductionStatus.CANCELLED
                        && p.getStatus() != ProductionStatus.COMPLETED)
                .count();

        Map<UUID, ShowProduction> productionById = productions.stream()
                .collect(Collectors.toMap(ShowProduction::getId, Function.identity()));

        List<Rehearsal> upcomingRehearsals = rehearsalRepository
                .findByStartTimeAfterOrderByStartTimeAsc(Instant.now()).stream().limit(5).toList();
        List<Map<String, Object>> rehearsals = upcomingRehearsals.stream().map(r -> {
            ShowProduction production = productionById.get(r.getProductionId());
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", r.getId());
            map.put("title", r.getTitle());
            map.put("startTime", r.getStartTime());
            map.put("endTime", r.getEndTime());
            map.put("location", r.getLocation());
            map.put("status", r.getStatus());
            map.put("productionName", production == null ? "—" : production.getName());
            map.put("accentColor", production == null ? "#7c5cff" : production.getAccentColor());
            return map;
        }).toList();

        List<Map<String, Object>> productionHealth = new ArrayList<>();
        for (ShowProduction production : productions.stream().limit(6).toList()) {
            Map<String, Object> health = new LinkedHashMap<>();
            health.put("id", production.getId());
            health.put("name", production.getName());
            health.put("status", production.getStatus());
            health.put("startDate", production.getStartDate());
            health.put("endDate", production.getEndDate());
            health.put("accentColor", production.getAccentColor());
            health.put("contractValue", production.getContractValue());
            productionRepository.findById(production.getId()).ifPresent(p -> {
            });
            venueRepository.findById(production.getVenueId() == null ? UUID.randomUUID() : production.getVenueId())
                    .ifPresent(v -> health.put("venueName", v.getName()));

            budgetRepository.findFirstByProductionIdOrderByRevisionDesc(production.getId()).ifPresent(budget -> {
                Map<String, Object> analysis = budgetService.analysis(budget.getId());
                health.put("budget", analysis.get("planned"));
                health.put("actual", analysis.get("actual"));
                health.put("forecast", analysis.get("forecast"));
                health.put("profitability", analysis.get("profitability"));
                health.put("budgetStatus", budget.getStatus());
            });
            timelineRepository.findFirstByProductionIdOrderByRevisionDesc(production.getId())
                    .ifPresent(timeline -> {
                        long scenes = sceneRepository.countByTimelineId(timeline.getId());
                        health.put("timelineVersion", timeline.getRevision());
                        health.put("timelineStatus", timeline.getStatus());
                        health.put("sceneCount", scenes);
                    });
            List<LightingCue> cues = cueRepository.findByProductionIdOrderByCueNumberAsc(production.getId());
            health.put("cueCount", cues.size());
            health.put("unapprovedCues", cues.stream().filter(c -> !c.isApproved()).count());
            long rehearsalsCount = rehearsalRepository.findByProductionIdOrderByStartTimeAsc(production.getId())
                    .stream().filter(r -> r.getStartTime().isAfter(Instant.now())).count();
            health.put("upcomingRehearsals", rehearsalsCount);
            productionHealth.add(health);
        }

        List<Map<String, Object>> portfolio = budgetService.portfolio();
        double plannedTotal = 0;
        double actualTotal = 0;
        double forecastTotal = 0;
        for (Map<String, Object> analysis : portfolio) {
            plannedTotal += number(analysis, "planned", "total");
            actualTotal += number(analysis, "actual", "total");
            forecastTotal += number(analysis, "forecast", "forecastTotal");
        }

        List<Map<String, Object>> activity = auditLogRepository
                .findTop50ByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId())
                .stream().limit(12)
                .map(log -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("id", log.getId());
                    map.put("action", log.getAction());
                    map.put("entityType", log.getEntityType());
                    map.put("entityId", log.getEntityId());
                    map.put("actorEmail", log.getActorEmail());
                    map.put("createdAt", log.getCreatedAt());
                    map.put("outcome", log.getOutcome());
                    return map;
                }).toList();

        Map<String, Object> equipment = equipmentService.stats();
        Map<String, Object> safety = safetyService.stats();
        Map<String, Object> crew = crewService.stats();

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("activeProductions", activeProductions);
        kpis.put("productionsTotal", productions.size());
        kpis.put("upcomingShows", upcomingShows);
        kpis.put("venues", venueRepository.count());
        kpis.put("stages", stageRepository.count());
        kpis.put("crewActive", crew.get("activeCrew"));
        kpis.put("equipmentTotal", equipment.get("total"));
        kpis.put("equipmentUtilization", equipment.get("utilizationPercent"));
        kpis.put("pendingApprovals", approvalRepository.countByStatus(ApprovalStatus.PENDING));
        kpis.put("unapprovedCues", cueRepository.countByApprovedFalse());
        kpis.put("openIncidents", safety.get("openIncidents"));
        kpis.put("criticalRisks", safety.get("criticalRisks"));
        kpis.put("pendingAiRecommendations", aiRecommendationRepository.count());
        kpis.put("budgetPlanned", round(plannedTotal));
        kpis.put("budgetActual", round(actualTotal));
        kpis.put("budgetForecast", round(forecastTotal));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("generatedAt", Instant.now());
        result.put("kpis", kpis);
        result.put("productionHealth", productionHealth);
        result.put("upcomingRehearsals", rehearsals);
        result.put("activity", activity);
        result.put("equipment", equipment);
        result.put("safety", safety);
        result.put("crew", crew);
        result.put("budgetPortfolio", portfolio);
        result.put("disclaimers", List.of(
                "Lighting previews are simulations, not validated photometric calculations.",
                "Venue models are layout visualizations, not certified safety simulations."));
        return result;
    }

    private double number(Map<String, Object> analysis, String section, String key) {
        Object node = analysis.get(section);
        if (node instanceof Map<?, ?> map) {
            Object value = map.get(key);
            if (value instanceof Number number) {
                return number.doubleValue();
            }
        }
        return 0;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
