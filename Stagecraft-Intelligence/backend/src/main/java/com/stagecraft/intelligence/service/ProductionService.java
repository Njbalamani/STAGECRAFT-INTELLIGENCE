package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.LightingCue;
import com.stagecraft.intelligence.domain.entity.ProductionScene;
import com.stagecraft.intelligence.domain.entity.ProductionTimeline;
import com.stagecraft.intelligence.domain.entity.ShowProduction;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ProductionStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.TimelineStatus;
import com.stagecraft.intelligence.repository.LightingCueRepository;
import com.stagecraft.intelligence.repository.ProductionSceneRepository;
import com.stagecraft.intelligence.repository.ProductionTimelineRepository;
import com.stagecraft.intelligence.repository.ShowProductionRepository;
import com.stagecraft.intelligence.repository.StageRepository;
import com.stagecraft.intelligence.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductionService {

    private static final Map<ProductionStatus, Set<ProductionStatus>> TRANSITIONS = Map.of(
            ProductionStatus.DRAFT, Set.of(ProductionStatus.PLANNING, ProductionStatus.CANCELLED),
            ProductionStatus.PLANNING, Set.of(ProductionStatus.REHEARSAL, ProductionStatus.DRAFT, ProductionStatus.CANCELLED),
            ProductionStatus.REHEARSAL, Set.of(ProductionStatus.APPROVED, ProductionStatus.PLANNING, ProductionStatus.CANCELLED),
            ProductionStatus.APPROVED, Set.of(ProductionStatus.LIVE, ProductionStatus.REHEARSAL, ProductionStatus.CANCELLED),
            ProductionStatus.LIVE, Set.of(ProductionStatus.COMPLETED, ProductionStatus.CANCELLED),
            ProductionStatus.COMPLETED, Set.of(),
            ProductionStatus.CANCELLED, Set.of(ProductionStatus.DRAFT)
    );

    private final ShowProductionRepository productionRepository;
    private final ProductionTimelineRepository timelineRepository;
    private final ProductionSceneRepository sceneRepository;
    private final LightingCueRepository cueRepository;
    private final VenueRepository venueRepository;
    private final StageRepository stageRepository;
    private final RealtimeEventService realtimeEventService;

    @Transactional(readOnly = true)
    public List<ShowProduction> list(ProductionStatus status) {
        return status == null
                ? productionRepository.findAllByOrderByStartDateDesc()
                : productionRepository.findByStatusOrderByStartDateAsc(status);
    }

    @Transactional(readOnly = true)
    public ShowProduction get(UUID id) {
        return productionRepository.findById(id).orElseThrow(() -> NotFoundException.of("Production", id));
    }

    @Transactional
    @Audited(action = "CREATE_PRODUCTION", entityType = "ShowProduction")
    public ShowProduction create(ShowProduction production) {
        production.setId(null);
        if (production.getVenueId() != null) {
            venueRepository.findById(production.getVenueId())
                    .orElseThrow(() -> NotFoundException.of("Venue", production.getVenueId()));
        }
        if (production.getStageId() != null) {
            stageRepository.findById(production.getStageId())
                    .orElseThrow(() -> NotFoundException.of("Stage", production.getStageId()));
        }
        if (production.getStatus() == null) {
            production.setStatus(ProductionStatus.DRAFT);
        }
        ShowProduction saved = productionRepository.save(production);
        realtimeEventService.publish(TenantContext.getTenantId(), "PRODUCTION_CREATED",
                Map.of("productionId", saved.getId(), "name", saved.getName()));
        return saved;
    }

    @Transactional
    @Audited(action = "UPDATE_PRODUCTION", entityType = "ShowProduction")
    public ShowProduction update(UUID id, ShowProduction payload) {
        ShowProduction production = get(id);
        production.setName(payload.getName());
        production.setCode(payload.getCode());
        production.setClient(payload.getClient());
        production.setVenueId(payload.getVenueId());
        production.setStageId(payload.getStageId());
        production.setStartDate(payload.getStartDate());
        production.setEndDate(payload.getEndDate());
        production.setDescription(payload.getDescription());
        production.setTechnicalDirector(payload.getTechnicalDirector());
        production.setProducerEmail(payload.getProducerEmail());
        production.setContractValue(payload.getContractValue());
        production.setAccentColor(payload.getAccentColor());
        production.setHeroTagline(payload.getHeroTagline());
        production.setCoverMediaId(payload.getCoverMediaId());
        production.setRegion(payload.getRegion());
        return productionRepository.save(production);
    }

    @Transactional
    @Audited(action = "UPDATE_PRODUCTION_STATUS", entityType = "ShowProduction")
    public ShowProduction changeStatus(UUID id, ProductionStatus target) {
        ShowProduction production = get(id);
        ProductionStatus current = production.getStatus();
        if (current == target) {
            return production;
        }
        Set<ProductionStatus> allowed = TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(target)) {
            throw new DomainConflictException("Invalid status transition " + current + " -> " + target);
        }
        production.setStatus(target);
        ShowProduction saved = productionRepository.save(production);
        realtimeEventService.publish(TenantContext.getTenantId(), "PRODUCTION_STATUS", Map.of(
                "productionId", saved.getId(),
                "name", saved.getName(),
                "status", saved.getStatus().name()));
        return saved;
    }

    @Transactional
    @Audited(action = "DELETE_PRODUCTION", entityType = "ShowProduction")
    public void delete(UUID id) {
        ShowProduction production = get(id);
        productionRepository.delete(production);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> detail(UUID id) {
        ShowProduction production = get(id);
        List<ProductionTimeline> timelines = timelineRepository.findByProductionIdOrderByRevisionDesc(id);
        List<LightingCue> cues = cueRepository.findByProductionIdOrderByCueNumberAsc(id);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("production", production);
        result.put("timelines", timelines);
        result.put("cueCount", cues.size());
        if (!timelines.isEmpty()) {
            result.put("scenes", sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timelines.get(0).getId()));
        }
        if (production.getVenueId() != null) {
            venueRepository.findById(production.getVenueId()).ifPresent(v -> result.put("venue", v));
        }
        if (production.getStageId() != null) {
            stageRepository.findById(production.getStageId()).ifPresent(s -> result.put("stage", s));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<ProductionTimeline> timelines(UUID productionId) {
        get(productionId);
        return timelineRepository.findByProductionIdOrderByRevisionDesc(productionId);
    }

    @Transactional(readOnly = true)
    public ProductionTimeline latestTimeline(UUID productionId) {
        return timelineRepository.findFirstByProductionIdOrderByRevisionDesc(productionId)
                .orElseThrow(() -> new NotFoundException("No timeline exists for this production"));
    }

    @Transactional
    @Audited(action = "CREATE_TIMELINE_VERSION", entityType = "ProductionTimeline")
    public ProductionTimeline createTimeline(UUID productionId, ProductionTimeline request, boolean copyPreviousScenes) {
        get(productionId);
        int nextVersion = timelineRepository.findFirstByProductionIdOrderByRevisionDesc(productionId)
                .map(t -> t.getRevision() + 1).orElse(1);
        ProductionTimeline timeline = new ProductionTimeline();
        timeline.setProductionId(productionId);
        timeline.setName(request.getName() == null ? "Show timeline" : request.getName());
        timeline.setRevision(nextVersion);
        timeline.setStatus(TimelineStatus.DRAFT);
        timeline.setNotes(request.getNotes());
        timeline.setStartAt(request.getStartAt());
        timeline.setStartOffsetSeconds(request.getStartOffsetSeconds() == null ? 0 : request.getStartOffsetSeconds());
        timeline.setCreatedBy(request.getCreatedBy());
        ProductionTimeline saved = timelineRepository.save(timeline);

        if (copyPreviousScenes) {
            timelineRepository.findByProductionIdOrderByRevisionDesc(productionId).stream()
                    .filter(t -> !t.getId().equals(saved.getId()))
                    .findFirst()
                    .ifPresent(previous -> sceneRepository.findByTimelineIdOrderByOrderIndexAsc(previous.getId())
                            .forEach(scene -> {
                                ProductionScene copy = new ProductionScene();
                                copy.setTimelineId(saved.getId());
                                copy.setProductionId(productionId);
                                copy.setName(scene.getName());
                                copy.setSceneType(scene.getSceneType());
                                copy.setOrderIndex(scene.getOrderIndex());
                                copy.setStartOffsetSeconds(scene.getStartOffsetSeconds());
                                copy.setDurationSeconds(scene.getDurationSeconds());
                                copy.setDependencyIds(scene.getDependencyIds());
                                copy.setNotes(scene.getNotes());
                                copy.setStageCueColor(scene.getStageCueColor());
                                sceneRepository.save(copy);
                            }));
        }
        return saved;
    }

    @Transactional
    @Audited(action = "UPDATE_TIMELINE", entityType = "ProductionTimeline")
    public ProductionTimeline updateTimeline(UUID timelineId, ProductionTimeline payload) {
        ProductionTimeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> NotFoundException.of("Timeline", timelineId));
        if (timeline.getStatus() == TimelineStatus.LOCKED) {
            throw new DomainConflictException("Locked timelines cannot be edited");
        }
        timeline.setName(payload.getName());
        timeline.setNotes(payload.getNotes());
        timeline.setStartAt(payload.getStartAt());
        timeline.setStartOffsetSeconds(payload.getStartOffsetSeconds());
        return timelineRepository.save(timeline);
    }

    @Transactional
    @Audited(action = "APPROVE_TIMELINE", entityType = "ProductionTimeline")
    public ProductionTimeline approveTimeline(UUID timelineId, String actorEmail) {
        ProductionTimeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> NotFoundException.of("Timeline", timelineId));
        timeline.setStatus(TimelineStatus.APPROVED);
        timeline.setApprovedBy(actorEmail);
        timeline.setApprovedAt(Instant.now());
        ProductionTimeline saved = timelineRepository.save(timeline);
        realtimeEventService.publish(TenantContext.getTenantId(), "TIMELINE_APPROVED", Map.of(
                "timelineId", saved.getId(), "productionId", saved.getProductionId(), "version", saved.getRevision()));
        return saved;
    }

    @Transactional
    @Audited(action = "LOCK_TIMELINE", entityType = "ProductionTimeline")
    public ProductionTimeline lockTimeline(UUID timelineId) {
        ProductionTimeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> NotFoundException.of("Timeline", timelineId));
        if (timeline.getStatus() != TimelineStatus.APPROVED) {
            throw new DomainConflictException("Only approved timelines can be locked");
        }
        timeline.setStatus(TimelineStatus.LOCKED);
        return timelineRepository.save(timeline);
    }

    @Transactional(readOnly = true)
    public List<ProductionScene> scenes(UUID timelineId) {
        return sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timelineId);
    }

    @Transactional
    @Audited(action = "CREATE_SCENE", entityType = "ProductionScene")
    public ProductionScene createScene(UUID timelineId, ProductionScene request) {
        ProductionTimeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> NotFoundException.of("Timeline", timelineId));
        ensureEditable(timeline);
        ProductionScene scene = new ProductionScene();
        scene.setTimelineId(timelineId);
        scene.setProductionId(timeline.getProductionId());
        scene.setName(request.getName() == null ? "New scene" : request.getName());
        scene.setSceneType(request.getSceneType());
        List<ProductionScene> existing = sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timelineId);
        scene.setOrderIndex(request.getOrderIndex() == null ? existing.size() : request.getOrderIndex());
        int defaultStart = existing.stream()
                .mapToInt(s -> s.getStartOffsetSeconds() + s.getDurationSeconds())
                .max().orElse(timeline.getStartOffsetSeconds() == null ? 0 : timeline.getStartOffsetSeconds());
        scene.setStartOffsetSeconds(request.getStartOffsetSeconds() == null
                ? defaultStart : request.getStartOffsetSeconds());
        scene.setDurationSeconds(request.getDurationSeconds() == null ? 600 : request.getDurationSeconds());
        scene.setDependencyIds(request.getDependencyIds());
        scene.setNotes(request.getNotes());
        scene.setStageCueColor(request.getStageCueColor());
        return sceneRepository.save(scene);
    }

    @Transactional
    @Audited(action = "UPDATE_SCENE", entityType = "ProductionScene")
    public ProductionScene updateScene(UUID sceneId, ProductionScene payload) {
        ProductionScene scene = sceneRepository.findById(sceneId)
                .orElseThrow(() -> NotFoundException.of("Scene", sceneId));
        ProductionTimeline timeline = timelineRepository.findById(scene.getTimelineId())
                .orElseThrow(() -> NotFoundException.of("Timeline", scene.getTimelineId()));
        ensureEditable(timeline);
        scene.setName(payload.getName());
        scene.setSceneType(payload.getSceneType());
        scene.setOrderIndex(payload.getOrderIndex());
        scene.setStartOffsetSeconds(payload.getStartOffsetSeconds());
        scene.setDurationSeconds(payload.getDurationSeconds());
        scene.setDependencyIds(payload.getDependencyIds());
        scene.setNotes(payload.getNotes());
        scene.setStageCueColor(payload.getStageCueColor());
        scene.setLocked(payload.isLocked());
        return sceneRepository.save(scene);
    }

    @Transactional
    @Audited(action = "DELETE_SCENE", entityType = "ProductionScene")
    public void deleteScene(UUID sceneId) {
        ProductionScene scene = sceneRepository.findById(sceneId)
                .orElseThrow(() -> NotFoundException.of("Scene", sceneId));
        ProductionTimeline timeline = timelineRepository.findById(scene.getTimelineId())
                .orElseThrow(() -> NotFoundException.of("Timeline", scene.getTimelineId()));
        ensureEditable(timeline);
        sceneRepository.delete(scene);
    }

    @Transactional
    @Audited(action = "REORDER_SCENES", entityType = "ProductionTimeline")
    public List<ProductionScene> reorderScenes(UUID timelineId, List<UUID> orderedSceneIds) {
        ProductionTimeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> NotFoundException.of("Timeline", timelineId));
        ensureEditable(timeline);
        List<ProductionScene> scenes = sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timelineId);
        Map<UUID, ProductionScene> byId = new HashMap<>();
        scenes.forEach(s -> byId.put(s.getId(), s));
        int cursor = timeline.getStartOffsetSeconds() == null ? 0 : timeline.getStartOffsetSeconds();
        int index = 0;
        for (UUID sceneId : orderedSceneIds) {
            ProductionScene scene = byId.get(sceneId);
            if (scene == null) {
                continue;
            }
            scene.setOrderIndex(index++);
            scene.setStartOffsetSeconds(cursor);
            cursor += scene.getDurationSeconds();
            sceneRepository.save(scene);
        }
        return sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timelineId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> analyzeTimeline(UUID timelineId) {
        ProductionTimeline timeline = timelineRepository.findById(timelineId)
                .orElseThrow(() -> NotFoundException.of("Timeline", timelineId));
        List<ProductionScene> scenes = sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timelineId);
        List<Map<String, Object>> issues = new ArrayList<>();
        Map<UUID, ProductionScene> byId = new HashMap<>();
        scenes.forEach(s -> byId.put(s.getId(), s));

        Map<UUID, List<UUID>> graph = new HashMap<>();
        for (ProductionScene scene : scenes) {
            List<UUID> deps = parseDependencies(scene.getDependencyIds());
            graph.put(scene.getId(), deps);
            for (UUID dep : deps) {
                if (!byId.containsKey(dep)) {
                    issues.add(issue("HIGH", "UNKNOWN_DEPENDENCY",
                            "Scene '" + scene.getName() + "' references a dependency that is not on this timeline",
                            scene));
                } else {
                    ProductionScene dependency = byId.get(dep);
                    int depEnd = dependency.getStartOffsetSeconds() + dependency.getDurationSeconds();
                    if (depEnd > scene.getStartOffsetSeconds()) {
                        issues.add(issue("HIGH", "DEPENDENCY_ORDER",
                                "Scene '" + scene.getName() + "' starts before dependency '"
                                        + dependency.getName() + "' finishes", scene));
                    }
                }
            }
        }

        Set<UUID> visiting = new HashSet<>();
        Set<UUID> visited = new HashSet<>();
        for (UUID sceneId : graph.keySet()) {
            if (hasCycle(sceneId, graph, visiting, visited)) {
                ProductionScene scene = byId.get(sceneId);
                issues.add(issue("CRITICAL", "DEPENDENCY_CYCLE",
                        "Circular dependency detected involving scene '" + scene.getName() + "'", scene));
                break;
            }
        }

        List<ProductionScene> sorted = new ArrayList<>(scenes);
        sorted.sort(Comparator.comparingInt(ProductionScene::getStartOffsetSeconds));
        for (int i = 1; i < sorted.size(); i++) {
            ProductionScene previous = sorted.get(i - 1);
            ProductionScene current = sorted.get(i);
            int previousEnd = previous.getStartOffsetSeconds() + previous.getDurationSeconds();
            if (current.getStartOffsetSeconds() < previousEnd) {
                issues.add(issue("MEDIUM", "SCENE_OVERLAP",
                        "Scene '" + current.getName() + "' overlaps '" + previous.getName() + "' by "
                                + (previousEnd - current.getStartOffsetSeconds()) + "s", current));
            }
        }

        List<LightingCue> cues = cueRepository.findByProductionIdOrderByCueNumberAsc(timeline.getProductionId());
        long unapproved = cues.stream().filter(c -> !c.isApproved()).count();
        if (unapproved > 0) {
            issues.add(Map.of(
                    "severity", "MEDIUM",
                    "type", "CUES_UNAPPROVED",
                    "message", unapproved + " lighting cue(s) still require technical approval",
                    "sceneId", "",
                    "sceneName", ""
            ));
        }

        int totalDuration = scenes.stream()
                .mapToInt(s -> s.getStartOffsetSeconds() + s.getDurationSeconds())
                .max().orElse(0);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("timelineId", timelineId);
        result.put("version", timeline.getRevision());
        result.put("status", timeline.getStatus());
        result.put("sceneCount", scenes.size());
        result.put("totalDurationSeconds", totalDuration);
        result.put("cueCount", cues.size());
        result.put("unapprovedCues", unapproved);
        result.put("issues", issues);
        result.put("valid", issues.stream().noneMatch(i ->
                "CRITICAL".equals(i.get("severity")) || "HIGH".equals(i.get("severity"))));
        return result;
    }

    private Map<String, Object> issue(String severity, String type, String message, ProductionScene scene) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("severity", severity);
        map.put("type", type);
        map.put("message", message);
        map.put("sceneId", scene.getId().toString());
        map.put("sceneName", scene.getName());
        return map;
    }

    private boolean hasCycle(UUID node, Map<UUID, List<UUID>> graph, Set<UUID> visiting, Set<UUID> visited) {
        if (visited.contains(node)) {
            return false;
        }
        if (!visiting.add(node)) {
            return true;
        }
        for (UUID next : graph.getOrDefault(node, List.of())) {
            if (hasCycle(next, graph, visiting, visited)) {
                return true;
            }
        }
        visiting.remove(node);
        visited.add(node);
        return false;
    }

    private List<UUID> parseDependencies(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        Arrays.stream(raw.split("[,\\s]+")).filter(s -> !s.isBlank()).forEach(value -> {
            try {
                result.add(UUID.fromString(value));
            } catch (IllegalArgumentException ignored) {
            }
        });
        return result;
    }

    private void ensureEditable(ProductionTimeline timeline) {
        if (timeline.getStatus() == TimelineStatus.LOCKED) {
            throw new DomainConflictException("Locked timelines cannot be edited");
        }
    }
}
