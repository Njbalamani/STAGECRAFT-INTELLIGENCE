package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.LightingCue;
import com.stagecraft.intelligence.domain.entity.LightingFixture;
import com.stagecraft.intelligence.domain.entity.LightingPreset;
import com.stagecraft.intelligence.domain.entity.ProductionScene;
import com.stagecraft.intelligence.domain.entity.ProductionTimeline;
import com.stagecraft.intelligence.domain.entity.ShowProduction;
import com.stagecraft.intelligence.repository.LightingCueRepository;
import com.stagecraft.intelligence.repository.LightingFixtureRepository;
import com.stagecraft.intelligence.repository.LightingPresetRepository;
import com.stagecraft.intelligence.repository.ProductionSceneRepository;
import com.stagecraft.intelligence.repository.ProductionTimelineRepository;
import com.stagecraft.intelligence.repository.ShowProductionRepository;
import com.stagecraft.intelligence.repository.StageRepository;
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
public class LightingService {

    public static final String SIMULATION_DISCLAIMER =
            "SIMULATION PREVIEW ONLY - these visual states are not validated photometric or physical lighting "
                    + "calculations. Confirm all fixtures and power plans with a qualified lighting professional.";

    private final LightingFixtureRepository fixtureRepository;
    private final LightingPresetRepository presetRepository;
    private final LightingCueRepository cueRepository;
    private final StageRepository stageRepository;
    private final ShowProductionRepository productionRepository;
    private final ProductionTimelineRepository timelineRepository;
    private final ProductionSceneRepository sceneRepository;
    private final RealtimeEventService realtimeEventService;

    @Transactional(readOnly = true)
    public List<LightingFixture> fixtures(UUID stageId) {
        if (stageId == null) {
            return fixtureRepository.findAll();
        }
        return fixtureRepository.findByStageIdOrderByNameAsc(stageId);
    }

    @Transactional
    @Audited(action = "CREATE_FIXTURE", entityType = "LightingFixture")
    public LightingFixture createFixture(LightingFixture fixture) {
        fixture.setId(null);
        stageRepository.findById(fixture.getStageId())
                .orElseThrow(() -> NotFoundException.of("Stage", fixture.getStageId()));
        return fixtureRepository.save(fixture);
    }

    @Transactional
    @Audited(action = "UPDATE_FIXTURE", entityType = "LightingFixture")
    public LightingFixture updateFixture(UUID id, LightingFixture payload) {
        LightingFixture fixture = fixtureRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Lighting fixture", id));
        fixture.setName(payload.getName());
        fixture.setManufacturer(payload.getManufacturer());
        fixture.setModel(payload.getModel());
        fixture.setFixtureType(payload.getFixtureType());
        fixture.setDmxUniverse(payload.getDmxUniverse());
        fixture.setDmxAddress(payload.getDmxAddress());
        fixture.setChannelCount(payload.getChannelCount());
        fixture.setPowerWatts(payload.getPowerWatts());
        fixture.setPositionX(payload.getPositionX());
        fixture.setPositionY(payload.getPositionY());
        fixture.setPositionZ(payload.getPositionZ());
        fixture.setRotationDegrees(payload.getRotationDegrees());
        fixture.setColorHex(payload.getColorHex());
        fixture.setIntensity(payload.getIntensity());
        fixture.setPanDegrees(payload.getPanDegrees());
        fixture.setTiltDegrees(payload.getTiltDegrees());
        fixture.setZoomDegrees(payload.getZoomDegrees());
        fixture.setActive(payload.isActive());
        fixture.setNotes(payload.getNotes());
        return fixtureRepository.save(fixture);
    }

    @Transactional
    @Audited(action = "DELETE_FIXTURE", entityType = "LightingFixture")
    public void deleteFixture(UUID id) {
        LightingFixture fixture = fixtureRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Lighting fixture", id));
        fixtureRepository.delete(fixture);
    }

    @Transactional
    @Audited(action = "TEST_FIXTURE", entityType = "LightingFixture")
    public Map<String, Object> testFixture(UUID id, Integer intensity) {
        LightingFixture fixture = fixtureRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Lighting fixture", id));
        int level = intensity == null ? fixture.getIntensity() : Math.max(0, Math.min(100, intensity));
        Map<String, Object> payload = Map.of(
                "simulation", true,
                "disclaimer", SIMULATION_DISCLAIMER,
                "fixtureId", fixture.getId(),
                "fixtureName", fixture.getName(),
                "intensity", level,
                "colorHex", fixture.getColorHex(),
                "issuedAt", Instant.now().toString()
        );
        realtimeEventService.publish(TenantContext.getTenantId(), "FIXTURE_TEST", payload);
        return payload;
    }

    @Transactional(readOnly = true)
    public List<LightingPreset> presets(UUID stageId) {
        if (stageId == null) {
            return presetRepository.findAll();
        }
        return presetRepository.findByStageIdOrderByNameAsc(stageId);
    }

    @Transactional
    @Audited(action = "CREATE_LIGHTING_PRESET", entityType = "LightingPreset")
    public LightingPreset createPreset(LightingPreset preset) {
        preset.setId(null);
        stageRepository.findById(preset.getStageId())
                .orElseThrow(() -> NotFoundException.of("Stage", preset.getStageId()));
        return presetRepository.save(preset);
    }

    @Transactional
    @Audited(action = "UPDATE_LIGHTING_PRESET", entityType = "LightingPreset")
    public LightingPreset updatePreset(UUID id, LightingPreset payload) {
        LightingPreset preset = presetRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Lighting preset", id));
        preset.setName(payload.getName());
        preset.setDescription(payload.getDescription());
        preset.setConfigJson(payload.getConfigJson());
        preset.setFavorite(payload.isFavorite());
        preset.setColorHex(payload.getColorHex());
        return presetRepository.save(preset);
    }

    @Transactional
    @Audited(action = "DELETE_LIGHTING_PRESET", entityType = "LightingPreset")
    public void deletePreset(UUID id) {
        LightingPreset preset = presetRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Lighting preset", id));
        presetRepository.delete(preset);
    }

    @Transactional(readOnly = true)
    public List<LightingCue> cues(UUID productionId) {
        if (productionId == null) {
            return cueRepository.findAll();
        }
        return cueRepository.findByProductionIdOrderByCueNumberAsc(productionId);
    }

    @Transactional
    @Audited(action = "CREATE_LIGHTING_CUE", entityType = "LightingCue")
    public LightingCue createCue(LightingCue cue) {
        cue.setId(null);
        productionRepository.findById(cue.getProductionId())
                .orElseThrow(() -> NotFoundException.of("Production", cue.getProductionId()));
        if (cue.getSceneId() != null) {
            sceneRepository.findById(cue.getSceneId())
                    .orElseThrow(() -> NotFoundException.of("Scene", cue.getSceneId()));
        }
        return cueRepository.save(cue);
    }

    @Transactional
    @Audited(action = "UPDATE_LIGHTING_CUE", entityType = "LightingCue")
    public LightingCue updateCue(UUID id, LightingCue payload) {
        LightingCue cue = cueRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Lighting cue", id));
        cue.setSceneId(payload.getSceneId());
        cue.setCueNumber(payload.getCueNumber());
        cue.setLabel(payload.getLabel());
        cue.setFadeInSeconds(payload.getFadeInSeconds());
        cue.setFadeOutSeconds(payload.getFadeOutSeconds());
        cue.setStateJson(payload.getStateJson());
        cue.setNotes(payload.getNotes());
        return cueRepository.save(cue);
    }

    @Transactional
    @Audited(action = "APPROVE_LIGHTING_CUE", entityType = "LightingCue")
    public LightingCue approveCue(UUID id, String approvedBy) {
        LightingCue cue = cueRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Lighting cue", id));
        cue.setApproved(true);
        cue.setApprovedBy(approvedBy);
        cue.setApprovedAt(Instant.now());
        LightingCue saved = cueRepository.save(cue);
        realtimeEventService.publish(TenantContext.getTenantId(), "CUE_APPROVED", Map.of(
                "cueId", saved.getId(), "productionId", saved.getProductionId(), "label", saved.getLabel()));
        return saved;
    }

    @Transactional
    @Audited(action = "DELETE_LIGHTING_CUE", entityType = "LightingCue")
    public void deleteCue(UUID id) {
        LightingCue cue = cueRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Lighting cue", id));
        cueRepository.delete(cue);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> rehearsalPreview(UUID productionId, UUID sceneId) {
        ShowProduction production = productionRepository.findById(productionId)
                .orElseThrow(() -> NotFoundException.of("Production", productionId));
        List<LightingCue> cues = cueRepository.findByProductionIdOrderByCueNumberAsc(productionId);
        if (sceneId != null) {
            cues = cues.stream().filter(c -> sceneId.equals(c.getSceneId())).toList();
        }
        List<LightingFixture> fixtures = production.getStageId() == null
                ? fixtureRepository.findAll()
                : fixtureRepository.findByStageIdOrderByNameAsc(production.getStageId());
        List<ProductionTimeline> timelines = timelineRepository.findByProductionIdOrderByRevisionDesc(productionId);
        List<ProductionScene> scenes = timelines.isEmpty()
                ? List.of()
                : sceneRepository.findByTimelineIdOrderByOrderIndexAsc(timelines.get(0).getId());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("simulation", true);
        result.put("disclaimer", SIMULATION_DISCLAIMER);
        result.put("productionId", productionId);
        result.put("productionName", production.getName());
        result.put("stageId", production.getStageId());
        result.put("fixtureCount", fixtures.size());
        result.put("cueCount", cues.size());
        result.put("cues", cues);
        result.put("fixtures", fixtures);
        result.put("scenes", scenes);
        result.put("previewEnabled", true);
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> stats() {
        return Map.of(
                "fixtures", fixtureRepository.count(),
                "activeFixtures", fixtureRepository.countByActiveTrue(),
                "unapprovedCues", cueRepository.countByApprovedFalse()
        );
    }
}
