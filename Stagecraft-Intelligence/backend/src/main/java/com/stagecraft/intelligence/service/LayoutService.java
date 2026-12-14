package com.stagecraft.intelligence.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.domain.entity.Stage;
import com.stagecraft.intelligence.domain.entity.StageAsset;
import com.stagecraft.intelligence.domain.entity.StageLayout;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AssetType;
import com.stagecraft.intelligence.repository.StageAssetRepository;
import com.stagecraft.intelligence.repository.StageLayoutRepository;
import com.stagecraft.intelligence.repository.StageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LayoutService {

    private static final String EMPTY_GRAPH = "{\"objects\":[],\"environment\":{}}";

    private final StageLayoutRepository layoutRepository;
    private final StageAssetRepository assetRepository;
    private final StageRepository stageRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<StageLayout> list(UUID stageId) {
        return layoutRepository.findByStageIdOrderByRevisionDesc(stageId);
    }

    @Transactional(readOnly = true)
    public StageLayout get(UUID id) {
        return layoutRepository.findById(id).orElseThrow(() -> NotFoundException.of("Stage layout", id));
    }

    @Transactional
    @Audited(action = "CREATE_LAYOUT_VERSION", entityType = "StageLayout")
    public StageLayout create(UUID stageId, StageLayout payload) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> NotFoundException.of("Stage", stageId));
        int nextVersion = layoutRepository.findFirstByStageIdOrderByRevisionDesc(stageId)
                .map(l -> l.getRevision() + 1).orElse(1);
        layoutRepository.findByStageIdAndCurrentTrue(stageId).forEach(l -> {
            l.setCurrent(false);
            layoutRepository.save(l);
        });

        StageLayout layout = new StageLayout();
        layout.setStageId(stageId);
        layout.setVenueId(stage.getVenueId());
        layout.setName(payload.getName() == null ? stage.getName() + " layout" : payload.getName());
        layout.setRevision(nextVersion);
        layout.setCurrent(true);
        layout.setSceneGraphJson(normalizeGraph(payload.getSceneGraphJson()));
        layout.setCameraJson(payload.getCameraJson());
        layout.setNotes(payload.getNotes());
        layout.setCreatedBy(payload.getCreatedBy());
        layout = layoutRepository.save(layout);
        syncAssets(layout, stageId);
        return layout;
    }

    @Transactional
    @Audited(action = "UPDATE_LAYOUT", entityType = "StageLayout")
    public StageLayout update(UUID id, StageLayout payload) {
        StageLayout layout = get(id);
        if (payload.getName() != null) {
            layout.setName(payload.getName());
        }
        if (payload.getSceneGraphJson() != null) {
            layout.setSceneGraphJson(payload.getSceneGraphJson());
        }
        if (payload.getCameraJson() != null) {
            layout.setCameraJson(payload.getCameraJson());
        }
        if (payload.getNotes() != null) {
            layout.setNotes(payload.getNotes());
        }
        layout = layoutRepository.save(layout);
        syncAssets(layout, layout.getStageId());
        return layout;
    }

    @Transactional
    @Audited(action = "SAVE_LAYOUT_AS_VERSION", entityType = "StageLayout")
    public StageLayout saveAsVersion(UUID id, StageLayout payload) {
        StageLayout source = get(id);
        StageLayout request = payload == null ? new StageLayout() : payload;
        request.setSceneGraphJson(request.getSceneGraphJson() == null
                ? source.getSceneGraphJson() : request.getSceneGraphJson());
        request.setName(request.getName() == null ? source.getName() : request.getName());
        request.setCameraJson(request.getCameraJson() == null ? source.getCameraJson() : request.getCameraJson());
        return create(source.getStageId(), request);
    }

    @Transactional
    @Audited(action = "SET_CURRENT_LAYOUT", entityType = "StageLayout")
    public StageLayout setCurrent(UUID id) {
        StageLayout target = get(id);
        layoutRepository.findByStageIdAndCurrentTrue(target.getStageId()).forEach(l -> {
            if (!l.getId().equals(id)) {
                l.setCurrent(false);
                layoutRepository.save(l);
            }
        });
        target.setCurrent(true);
        return layoutRepository.save(target);
    }

    @Transactional
    @Audited(action = "DELETE_LAYOUT", entityType = "StageLayout")
    public void delete(UUID id) {
        StageLayout layout = get(id);
        assetRepository.deleteByLayoutId(id);
        layoutRepository.delete(layout);
    }

    @Transactional(readOnly = true)
    public List<StageAsset> assets(UUID layoutId) {
        get(layoutId);
        return assetRepository.findByLayoutId(layoutId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> compare(UUID leftId, UUID rightId) {
        if (leftId.equals(rightId)) {
            throw new DomainConflictException("Select two different layout versions to compare");
        }
        StageLayout left = get(leftId);
        StageLayout right = get(rightId);
        Map<String, JsonNode> leftObjects = objectMap(left.getSceneGraphJson());
        Map<String, JsonNode> rightObjects = objectMap(right.getSceneGraphJson());

        List<Map<String, Object>> added = new ArrayList<>();
        List<Map<String, Object>> removed = new ArrayList<>();
        List<Map<String, Object>> modified = new ArrayList<>();

        Set<String> allKeys = new HashSet<>(leftObjects.keySet());
        allKeys.addAll(rightObjects.keySet());
        for (String key : allKeys) {
            JsonNode l = leftObjects.get(key);
            JsonNode r = rightObjects.get(key);
            if (l == null) {
                added.add(summarizeObject(r));
            } else if (r == null) {
                removed.add(summarizeObject(l));
            } else if (!canonical(l).equals(canonical(r))) {
                Map<String, Object> diff = new LinkedHashMap<>();
                diff.put("objectId", key);
                diff.put("name", text(r, "name", key));
                diff.put("before", summarizeObject(l));
                diff.put("after", summarizeObject(r));
                diff.put("changes", describeChanges(l, r));
                modified.add(diff);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("left", Map.of("id", left.getId(), "name", left.getName(), "version", left.getRevision()));
        result.put("right", Map.of("id", right.getId(), "name", right.getName(), "version", right.getRevision()));
        result.put("added", added);
        result.put("removed", removed);
        result.put("modified", modified);
        result.put("summary", Map.of(
                "added", added.size(),
                "removed", removed.size(),
                "modified", modified.size(),
                "unchanged", Math.max(0, allKeys.size() - added.size() - removed.size() - modified.size())
        ));
        return result;
    }

    public String exportGraph(UUID id) {
        return get(id).getSceneGraphJson();
    }

    private void syncAssets(StageLayout layout, UUID stageId) {
        assetRepository.deleteByLayoutId(layout.getId());
        try {
            JsonNode root = objectMapper.readTree(layout.getSceneGraphJson());
            JsonNode objects = root.path("objects");
            if (!objects.isArray()) {
                return;
            }
            for (JsonNode node : objects) {
                StageAsset asset = new StageAsset();
                asset.setLayoutId(layout.getId());
                asset.setStageId(stageId);
                asset.setName(text(node, "name", "Untitled object"));
                asset.setAssetType(parseAssetType(text(node, "assetType", text(node, "type", "CUSTOM"))));
                asset.setModelUrl(textOrNull(node, "modelUrl"));
                asset.setPositionX(number(node.path("position"), "x", 0));
                asset.setPositionY(number(node.path("position"), "y", 0));
                asset.setPositionZ(number(node.path("position"), "z", 0));
                asset.setRotationX(number(node.path("rotation"), "x", 0));
                asset.setRotationY(number(node.path("rotation"), "y", 0));
                asset.setRotationZ(number(node.path("rotation"), "z", 0));
                asset.setScaleX(number(node.path("scale"), "x", 1));
                asset.setScaleY(number(node.path("scale"), "y", 1));
                asset.setScaleZ(number(node.path("scale"), "z", 1));
                asset.setWidth(number(node, "width", 1));
                asset.setHeight(number(node, "height", 1));
                asset.setDepth(number(node, "depth", 1));
                asset.setColorHex(text(node, "colorHex", text(node, "color", "#7c5cff")));
                asset.setGroupId(textOrNull(node, "groupId"));
                asset.setLocked(node.path("locked").asBoolean(false));
                asset.setHidden(node.path("hidden").asBoolean(false));
                asset.setMetadataJson(node.path("metadata").isMissingNode() ? null : node.path("metadata").toString());
                assetRepository.save(asset);
            }
        } catch (Exception ex) {
            throw new IllegalArgumentException("Scene graph could not be parsed: " + ex.getMessage(), ex);
        }
    }

    private Map<String, JsonNode> objectMap(String graph) {
        Map<String, JsonNode> map = new LinkedHashMap<>();
        try {
            JsonNode root = objectMapper.readTree(graph == null || graph.isBlank() ? EMPTY_GRAPH : graph);
            JsonNode objects = root.path("objects");
            if (objects.isArray()) {
                int index = 0;
                for (JsonNode node : objects) {
                    String key = textOrNull(node, "id");
                    if (key == null) {
                        key = "index-" + index;
                    }
                    map.put(key, node);
                    index++;
                }
            }
        } catch (Exception ex) {
            throw new IllegalArgumentException("Scene graph could not be parsed: " + ex.getMessage(), ex);
        }
        return map;
    }

    private Map<String, Object> summarizeObject(JsonNode node) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("id", text(node, "id", ""));
        summary.put("name", text(node, "name", ""));
        summary.put("type", text(node, "type", text(node, "assetType", "CUSTOM")));
        summary.put("position", node.path("position"));
        return summary;
    }

    private List<String> describeChanges(JsonNode left, JsonNode right) {
        List<String> changes = new ArrayList<>();
        for (String field : List.of("name", "assetType", "type", "groupId", "modelUrl")) {
            if (!Objects.equals(textOrNull(left, field), textOrNull(right, field))) {
                changes.add(field);
            }
        }
        for (String field : List.of("position", "rotation", "scale")) {
            if (!identical(left.path(field), right.path(field))) {
                changes.add(field);
            }
        }
        if (changes.isEmpty()) {
            changes.add("metadata");
        }
        return changes;
    }

    private boolean identical(JsonNode a, JsonNode b) {
        return canonical(a).equals(canonical(b));
    }

    private String canonical(JsonNode node) {
        try {
            return objectMapper.writeValueAsString(node);
        } catch (Exception ex) {
            return String.valueOf(node);
        }
    }

    private String normalizeGraph(String json) {
        if (json == null || json.isBlank()) {
            return EMPTY_GRAPH;
        }
        try {
            objectMapper.readTree(json);
            return json;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Scene graph is not valid JSON");
        }
    }

    private AssetType parseAssetType(String value) {
        try {
            return AssetType.valueOf(value.toUpperCase());
        } catch (Exception ex) {
            return AssetType.CUSTOM;
        }
    }

    private String text(JsonNode node, String field, String fallback) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? fallback : value.asText();
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }

    private double number(JsonNode node, String field, double fallback) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? fallback : value.asDouble(fallback);
    }
}
