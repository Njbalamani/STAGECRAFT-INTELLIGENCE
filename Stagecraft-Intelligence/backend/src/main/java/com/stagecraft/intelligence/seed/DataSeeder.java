package com.stagecraft.intelligence.seed;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.AiRecommendation;
import com.stagecraft.intelligence.domain.entity.ApprovalRequest;
import com.stagecraft.intelligence.domain.entity.AuditLog;
import com.stagecraft.intelligence.domain.entity.CrewAssignment;
import com.stagecraft.intelligence.domain.entity.CrewMember;
import com.stagecraft.intelligence.domain.entity.EquipmentAsset;
import com.stagecraft.intelligence.domain.entity.IncidentRecord;
import com.stagecraft.intelligence.domain.entity.LightingCue;
import com.stagecraft.intelligence.domain.entity.LightingFixture;
import com.stagecraft.intelligence.domain.entity.LightingPreset;
import com.stagecraft.intelligence.domain.entity.MaintenanceRecord;
import com.stagecraft.intelligence.domain.entity.MediaAsset;
import com.stagecraft.intelligence.domain.entity.ProductionBudget;
import com.stagecraft.intelligence.domain.entity.ProductionScene;
import com.stagecraft.intelligence.domain.entity.ProductionTimeline;
import com.stagecraft.intelligence.domain.entity.Rehearsal;
import com.stagecraft.intelligence.domain.entity.RiskEntry;
import com.stagecraft.intelligence.domain.entity.SafetyInspection;
import com.stagecraft.intelligence.domain.entity.ShowProduction;
import com.stagecraft.intelligence.domain.entity.Stage;
import com.stagecraft.intelligence.domain.entity.StageLayout;
import com.stagecraft.intelligence.domain.entity.Tenant;
import com.stagecraft.intelligence.domain.entity.User;
import com.stagecraft.intelligence.domain.entity.Vendor;
import com.stagecraft.intelligence.domain.entity.Venue;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AiRecommendationStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ApprovalStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ApprovalType;
import com.stagecraft.intelligence.domain.enums.DomainEnums.AssignmentStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.BudgetStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.CrewRole;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentCategory;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentCondition;
import com.stagecraft.intelligence.domain.enums.DomainEnums.EquipmentStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.FixtureType;
import com.stagecraft.intelligence.domain.enums.DomainEnums.IncidentSeverity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.IncidentStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.InspectionStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MaintenanceStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MaintenanceType;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MediaCategory;
import com.stagecraft.intelligence.domain.enums.DomainEnums.ProductionStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.RehearsalStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.RiskLevel;
import com.stagecraft.intelligence.domain.enums.DomainEnums.RiskStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.Role;
import com.stagecraft.intelligence.domain.enums.DomainEnums.SceneType;
import com.stagecraft.intelligence.domain.enums.DomainEnums.StageStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.TenantStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.TimelineStatus;
import com.stagecraft.intelligence.domain.enums.DomainEnums.VendorCategory;
import com.stagecraft.intelligence.repository.AiRecommendationRepository;
import com.stagecraft.intelligence.repository.ApprovalRequestRepository;
import com.stagecraft.intelligence.repository.AuditLogRepository;
import com.stagecraft.intelligence.repository.CrewAssignmentRepository;
import com.stagecraft.intelligence.repository.CrewMemberRepository;
import com.stagecraft.intelligence.repository.EquipmentAssetRepository;
import com.stagecraft.intelligence.repository.IncidentRecordRepository;
import com.stagecraft.intelligence.repository.LightingCueRepository;
import com.stagecraft.intelligence.repository.LightingFixtureRepository;
import com.stagecraft.intelligence.repository.LightingPresetRepository;
import com.stagecraft.intelligence.repository.MaintenanceRecordRepository;
import com.stagecraft.intelligence.repository.MediaAssetRepository;
import com.stagecraft.intelligence.repository.ProductionBudgetRepository;
import com.stagecraft.intelligence.repository.ProductionSceneRepository;
import com.stagecraft.intelligence.repository.ProductionTimelineRepository;
import com.stagecraft.intelligence.repository.RehearsalRepository;
import com.stagecraft.intelligence.repository.RiskEntryRepository;
import com.stagecraft.intelligence.repository.SafetyInspectionRepository;
import com.stagecraft.intelligence.repository.ShowProductionRepository;
import com.stagecraft.intelligence.repository.StageLayoutRepository;
import com.stagecraft.intelligence.repository.StageRepository;
import com.stagecraft.intelligence.repository.TenantRepository;
import com.stagecraft.intelligence.repository.UserRepository;
import com.stagecraft.intelligence.repository.VendorRepository;
import com.stagecraft.intelligence.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final VenueRepository venueRepository;
    private final StageRepository stageRepository;
    private final StageLayoutRepository layoutRepository;
    private final LightingFixtureRepository fixtureRepository;
    private final LightingPresetRepository presetRepository;
    private final LightingCueRepository cueRepository;
    private final ShowProductionRepository productionRepository;
    private final ProductionTimelineRepository timelineRepository;
    private final ProductionSceneRepository sceneRepository;
    private final RehearsalRepository rehearsalRepository;
    private final CrewMemberRepository crewRepository;
    private final CrewAssignmentRepository assignmentRepository;
    private final EquipmentAssetRepository equipmentRepository;
    private final MaintenanceRecordRepository maintenanceRepository;
    private final VendorRepository vendorRepository;
    private final ProductionBudgetRepository budgetRepository;
    private final SafetyInspectionRepository inspectionRepository;
    private final IncidentRecordRepository incidentRepository;
    private final RiskEntryRepository riskRepository;
    private final ApprovalRequestRepository approvalRepository;
    private final MediaAssetRepository mediaRepository;
    private final AuditLogRepository auditRepository;
    private final AiRecommendationRepository aiRecommendationRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    @Value("${app.storage.root:../storage}")
    private String storageRoot;

    @Override
    public void run(String... args) {
        if (!seedEnabled || tenantRepository.findBySlugIgnoreCase("nebula-live").isPresent()) {
            return;
        }
        log.info("Seeding Stagecraft Intelligence demo workspace");
        try {
            seedPrimaryTenant();
            seedSecondaryTenant();
        } catch (Exception ex) {
            log.error("Demo seeding failed", ex);
        } finally {
            TenantContext.clear();
        }
        log.info("Demo seeding complete");
    }

    private void seedPrimaryTenant() throws Exception {
        Tenant tenant = new Tenant();
        tenant.setName("Nebula Live");
        tenant.setSlug("nebula-live");
        tenant.setPlan("ENTERPRISE");
        tenant.setRegion("us-east");
        tenant.setStatus(TenantStatus.ACTIVE);
        tenant.setAccentColor("#7c5cff");
        tenant.setLogoText("NL");
        tenant.setSeatLimit(120);
        tenant = tenantRepository.save(tenant);
        String tenantId = tenant.getId().toString();
        TenantContext.setTenantId(tenantId);

        seedUsers(tenantId);
        List<Venue> venues = seedVenues();
        List<Stage> stages = seedStages(venues);
        seedLayouts(stages);
        List<LightingFixture> fixtures = seedFixtures(stages.get(0));
        seedPresets(stages.get(0), fixtures);
        List<Vendor> vendors = seedVendors();
        List<CrewMember> crew = seedCrew();
        List<ShowProduction> productions = seedProductions(venues, stages);
        seedTimelinesAndCues(productions);
        seedRehearsals(productions);
        seedAssignments(productions, crew);
        List<EquipmentAsset> equipment = seedEquipment(vendors);
        seedMaintenance(equipment, vendors);
        seedBudgets(productions);
        List<SafetyInspection> inspections = seedSafety(venues, productions);
        seedIncidentsAndRisks(venues, productions);
        seedApprovals(productions, inspections);
        seedAiRecommendations(productions);
        seedMedia(tenantId, productions);
        seedAudit(tenantId);
    }

    private void seedSecondaryTenant() {
        Tenant tenant = new Tenant();
        tenant.setName("Aurora Stages");
        tenant.setSlug("aurora-stages");
        tenant.setPlan("PROFESSIONAL");
        tenant.setRegion("eu-west");
        tenant.setStatus(TenantStatus.ACTIVE);
        tenant.setAccentColor("#22d3ee");
        tenant.setLogoText("AS");
        tenant = tenantRepository.save(tenant);
        String tenantId = tenant.getId().toString();
        TenantContext.setTenantId(tenantId);

        User user = new User();
        user.setTenantId(tenantId);
        user.setEmail("rival@aurora.io");
        user.setFullName("Rhea Vale");
        user.setRole(Role.PLATFORM_ADMIN);
        user.setPasswordHash(passwordEncoder.encode("Rival#2026"));
        user.setAvatarColor("#22d3ee");
        userRepository.save(user);

        Venue venue = new Venue();
        venue.setName("Aurora Dome");
        venue.setCity("Berlin");
        venue.setCountry("Germany");
        venue.setCapacity(9200);
        venue.setVenueType("DOME");
        venue.setDescription("Secondary tenant venue used to verify strict tenant isolation.");
        venue.setDigitalTwinJson(json(Map.of("zones", List.of(), "safetyNote",
                "Layout visualization only - not a certified safety simulation.")));
        venueRepository.save(venue);
    }

    private void seedUsers(String tenantId) {
        addUser(tenantId, "admin@stagecraft.io", "Admin#2026", "Mira Sol", Role.PLATFORM_ADMIN, "#7c5cff");
        addUser(tenantId, "producer@stagecraft.io", "Producer#2026", "Dorian Vale", Role.PRODUCER, "#22d3ee");
        addUser(tenantId, "lighting@stagecraft.io", "Lighting#2026", "Kai Lumen", Role.LIGHTING_DESIGNER, "#ff3d81");
        addUser(tenantId, "crew@stagecraft.io", "Crew#2026", "Nova Reyes", Role.CREW, "#5cf2a4");
        addUser(tenantId, "safety@stagecraft.io", "Safety#2026", "Sable Orin", Role.SAFETY_OFFICER, "#ffb020");
        addUser(tenantId, "finance@stagecraft.io", "Finance#2026", "Elio March", Role.FINANCE, "#a78bfa");
    }

    private void addUser(String tenantId, String email, String password, String name, Role role, String color) {
        User user = new User();
        user.setTenantId(tenantId);
        user.setEmail(email);
        user.setFullName(name);
        user.setRole(role);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setAvatarColor(color);
        userRepository.save(user);
    }

    private List<Venue> seedVenues() {
        Venue helix = new Venue();
        helix.setName("Helix Arena");
        helix.setCity("Austin");
        helix.setCountry("United States");
        helix.setAddress("2200 Circuit Avenue");
        helix.setCapacity(18500);
        helix.setVenueType("ARENA");
        helix.setDescription("Flagship 18,500-capacity arena with a 24m proscenium, dual truss grids and a full backstage campus.");
        helix.setContactEmail("ops@helixarena.com");
        helix.setTimezone("America/Chicago");
        helix.setLatitude(30.2672);
        helix.setLongitude(-97.7431);
        helix.setThumbnailColor("#1b1240");
        helix.setDigitalTwinJson(json(digitalTwin("Helix Arena", 24, 16, 14, true)));

        Venue nocturne = new Venue();
        nocturne.setName("Nocturne Theatre");
        nocturne.setCity("London");
        nocturne.setCountry("United Kingdom");
        nocturne.setAddress("14 Lantern Lane");
        nocturne.setCapacity(2400);
        nocturne.setVenueType("THEATRE");
        nocturne.setDescription("Intimate Victorian proscenium theatre with a modern fly tower and restored acoustic shell.");
        nocturne.setContactEmail("stage@nocturnetheatre.co.uk");
        nocturne.setTimezone("Europe/London");
        nocturne.setLatitude(51.5072);
        nocturne.setLongitude(-0.1276);
        nocturne.setThumbnailColor("#0b2230");
        nocturne.setDigitalTwinJson(json(digitalTwin("Nocturne Theatre", 12, 9, 10, false)));

        return List.of(venueRepository.save(helix), venueRepository.save(nocturne));
    }

    private List<Stage> seedStages(List<Venue> venues) {
        Stage main = stage("Helix Main Stage", venues.get(0).getId(), 24, 16, 14,
                "PROSCENIUM", StageStatus.ACTIVE, "Primary arena stage with dual 24m truss grids.");
        Stage bStage = stage("Helix B Stage", venues.get(0).getId(), 16, 10, 9,
                "END_STAGE", StageStatus.CONFIGURING, "Second stage used for rehearsals and broadcast overflow.");
        Stage proscenium = stage("Nocturne Proscenium", venues.get(1).getId(), 12, 9, 10,
                "PROSCENIUM", StageStatus.ACTIVE, "Heritage stage with counterweight fly system.");
        return List.of(stageRepository.save(main), stageRepository.save(bStage), stageRepository.save(proscenium));
    }

    private Stage stage(String name, UUID venueId, double width, double depth, double height,
                        String type, StageStatus status, String notes) {
        Stage stage = new Stage();
        stage.setName(name);
        stage.setVenueId(venueId);
        stage.setWidth(width);
        stage.setDepth(depth);
        stage.setHeight(height);
        stage.setStageType(type);
        stage.setStatus(status);
        stage.setNotes(notes);
        stage.setGridSize(0.5);
        stage.setRiggingCapacity("18 t");
        return stage;
    }

    private void seedLayouts(List<Stage> stages) {
        Stage main = stages.get(0);
        String v1Graph = json(sceneGraph(main, "v1"));
        String v2Graph = json(sceneGraph(main, "v2"));
        layoutRepository.save(layout(main, "Neon Skyline - base rig", 1, false, v1Graph,
                "Initial rig with LED wall and front truss."));
        layoutRepository.save(layout(main, "Neon Skyline - current", 2, true, v2Graph,
                "Added side screens, risers and augmented truss positions."));
        Stage bStage = stages.get(1);
        layoutRepository.save(layout(bStage, "Broadcast rehearsal layout", 1, true,
                json(sceneGraph(bStage, "b1")), "Camera-ready end-stage configuration."));
        Stage proscenium = stages.get(2);
        layoutRepository.save(layout(proscenium, "Velvet Static - theatre layout", 1, true,
                json(sceneGraph(proscenium, "t1")), "Proscenium masking, portals and deck risers."));
    }

    private StageLayout layout(Stage stage, String name, int version, boolean current, String graph, String notes) {
        StageLayout layout = new StageLayout();
        layout.setStageId(stage.getId());
        layout.setVenueId(stage.getVenueId());
        layout.setName(name);
        layout.setRevision(version);
        layout.setCurrent(current);
        layout.setSceneGraphJson(graph);
        layout.setCameraJson(json(Map.of("position", List.of(18, 14, 26), "target", List.of(0, 2, 0),
                "fov", 45, "preset", "audience-overview")));
        layout.setNotes(notes);
        layout.setCreatedBy("lighting@stagecraft.io");
        return layout;
    }

    private Map<String, Object> sceneGraph(Stage stage, String variant) {
        List<Map<String, Object>> objects = new ArrayList<>();
        double width = stage.getWidth() == null ? 20 : stage.getWidth();
        double depth = stage.getDepth() == null ? 12 : stage.getDepth();

        objects.add(object(UUID.randomUUID().toString(), "Stage Deck", "PLATFORM",
                Map.of("x", 0, "y", -0.4, "z", 0), Map.of("x", 0, "y", 0, "z", 0),
                Map.of("x", 1, "y", 1, "z", 1), width, 0.8, depth, "#1b2130", "structure"));
        objects.add(object(UUID.randomUUID().toString(), "Main LED Wall", "LED_WALL",
                Map.of("x", 0, "y", 7, "z", -depth / 2 + 0.4), Map.of("x", 0, "y", 0, "z", 0),
                Map.of("x", 1, "y", 1, "z", 1), 18, 8, 0.4, "#22d3ee", "video"));
        objects.add(object(UUID.randomUUID().toString(), "Front Truss", "TRUSS",
                Map.of("x", 0, "y", 11, "z", 3.5), Map.of("x", 0, "y", 0, "z", 0),
                Map.of("x", 1, "y", 1, "z", 1), Math.min(width, 22), 0.6, 0.6, "#8b95a5", "rigging"));
        objects.add(object(UUID.randomUUID().toString(), "Mid Truss", "TRUSS",
                Map.of("x", 0, "y", 10, "z", -1), Map.of("x", 0, "y", 0, "z", 0),
                Map.of("x", 1, "y", 1, "z", 1), Math.min(width, 18), 0.6, 0.6, "#8b95a5", "rigging"));
        objects.add(object(UUID.randomUUID().toString(), "Stage Left Screen", "SCREEN",
                Map.of("x", -width / 2 + 1, "y", 6, "z", -1), Map.of("x", 0, "y", 18, "z", 0),
                Map.of("x", 1, "y", 1, "z", 1), 6, 4, 0.3, "#7c5cff", "video"));
        objects.add(object(UUID.randomUUID().toString(), "Stage Right Screen", "SCREEN",
                Map.of("x", width / 2 - 1, "y", 6, "z", -1), Map.of("x", 0, "y", -18, "z", 0),
                Map.of("x", 1, "y", 1, "z", 1), 6, 4, 0.3, "#7c5cff", "video"));
        objects.add(object(UUID.randomUUID().toString(), "Drum Riser", "RISER",
                Map.of("x", 0, "y", 0.4, "z", -2), Map.of("x", 0, "y", 0, "z", 0),
                Map.of("x", 1, "y", 1, "z", 1), 6, 1, 4, "#2b2440", "structure"));
        objects.add(object(UUID.randomUUID().toString(), "Downstage Steps", "RISER",
                Map.of("x", 0, "y", 0.25, "z", depth / 2 - 1), Map.of("x", 0, "y", 0, "z", 0),
                Map.of("x", 1, "y", 1, "z", 1), 8, 0.5, 2, "#1d2435", "structure"));

        if ("v2".equals(variant)) {
            objects.add(object(UUID.randomUUID().toString(), "Upstage Truss", "TRUSS",
                    Map.of("x", 0, "y", 12, "z", -depth / 2 + 2), Map.of("x", 0, "y", 0, "z", 0),
                    Map.of("x", 1, "y", 1, "z", 1), 14, 0.5, 0.5, "#8b95a5", "rigging"));
            objects.add(object(UUID.randomUUID().toString(), "Center Elevator", "PLATFORM",
                    Map.of("x", 0, "y", 0.1, "z", 1), Map.of("x", 0, "y", 0, "z", 0),
                    Map.of("x", 1, "y", 1, "z", 1), 5, 0.6, 3, "#283046", "structure"));
        }

        return Map.of(
                "version", "2.0",
                "objects", objects,
                "environment", Map.of(
                        "gridSize", 0.5,
                        "snapEnabled", true,
                        "background", "#05060a",
                        "stageDimensions", Map.of("width", width, "depth", depth,
                                "height", stage.getHeight() == null ? 10 : stage.getHeight())),
                "notices", List.of(
                        "Lighting preview is a simulation and not a validated photometric calculation.",
                        "Venue model is a layout visualization, not a certified safety simulation."));
    }

    private Map<String, Object> object(String id, String name, String type, Map<String, Object> position,
                                       Map<String, Object> rotation, Map<String, Object> scale,
                                       double width, double height, double depth, String color, String group) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("type", type);
        map.put("assetType", type);
        map.put("position", position);
        map.put("rotation", rotation);
        map.put("scale", scale);
        map.put("width", width);
        map.put("height", height);
        map.put("depth", depth);
        map.put("colorHex", color);
        map.put("groupId", group);
        map.put("locked", false);
        map.put("hidden", false);
        return map;
    }

    private Map<String, Object> digitalTwin(String name, double width, double depth, double height, boolean arena) {
        List<Map<String, Object>> zones = new ArrayList<>();
        zones.add(twinZone("stage", "Main Stage", "STAGE", 0, 0, 0, width, 1, depth, "#7c5cff",
                "Primary performance deck with " + (int) width + "m opening."));
        zones.add(twinZone("audience-floor", "Audience Floor", "AUDIENCE", 0, 0, depth / 2 + 10,
                width + 8, 1, 16, "#22d3ee", "General admission floor with pit barrier and ADA lanes."));
        zones.add(twinZone("audience-tier", "Seated Tiers", "AUDIENCE", 0, 3, depth / 2 + 22,
                width + 12, 6, 14, "#3b82f6", arena ? "Bowl seating across three tiers." : "Dress circle and balcony seating."));
        zones.add(twinZone("backstage", "Backstage", "BACKSTAGE", 0, 0, -depth / 2 - 8,
                width + 4, 6, 12, "#ff3d81", "Dressing rooms, quick-change lane and crew corridor."));
        zones.add(twinZone("storage", "Equipment Storage", "STORAGE", -width / 2 - 10, 0, -4,
                8, 5, 12, "#ffb020", "Racked fixtures, cable hampers and spare LED panels."));
        zones.add(twinZone("control", "Production Control", "CONTROL", width / 2 + 8, 4, 12,
                7, 4, 8, "#5cf2a4", "FOH audio, lighting console, video replay and show caller."));
        zones.add(twinZone("access", "Access Route A", "ACCESS", 0, 0.2, depth / 2 + 4,
                width, 0.2, 2, "#a78bfa", "Primary accessible route from loading dock to stage left."));
        zones.add(twinZone("infrastructure", "Technical Spine", "INFRASTRUCTURE", 0, 0, -depth / 2 - 1,
                width, 2, 1.5, "#94a3b8", "Power distribution, data backbone and dimmer racks."));
        return Map.of(
                "venueName", name,
                "zones", zones,
                "stage", Map.of("width", width, "depth", depth, "height", height),
                "safetyNote", "Interactive layout visualization only. Not a certified safety simulation. "
                        + "Use qualified professionals and approved emergency procedures for safety decisions.",
                "accessRoutes", List.of(
                        Map.of("name", "Loading Dock → Stage Left", "clearanceMeters", 2.4, "status", "CLEAR"),
                        Map.of("name", "FOH → Control Booth", "clearanceMeters", 1.8, "status", "CLEAR")));
    }

    private Map<String, Object> twinZone(String id, String name, String type, double x, double y, double z,
                                         double w, double h, double d, String color, String description) {
        return Map.of("id", id, "name", name, "type", type,
                "position", Map.of("x", x, "y", y, "z", z),
                "size", Map.of("width", w, "height", h, "depth", d),
                "colorHex", color, "description", description);
    }

    private List<LightingFixture> seedFixtures(Stage stage) {
        List<LightingFixture> fixtures = new ArrayList<>();
        String[] colors = {"#7c5cff", "#22d3ee", "#ff3d81", "#ffb020", "#5cf2a4"};
        for (int i = 0; i < 8; i++) {
            fixtures.add(fixture(stage.getId(), "MH-F" + (i + 1), FixtureType.MOVING_HEAD, 1, 1 + i * 32,
                    27, 235, -8 + i * 2.3, 11, 3.5, colors[i % colors.length], 85));
        }
        for (int i = 0; i < 8; i++) {
            fixtures.add(fixture(stage.getId(), "WS-M" + (i + 1), FixtureType.WASH, 2, 1 + i * 24,
                    19, 410, -7 + i * 2, 10, -1, "#22d3ee", 65));
        }
        for (int i = 0; i < 4; i++) {
            fixtures.add(fixture(stage.getId(), "BM-S" + (i + 1), FixtureType.BEAM, 3, 1 + i * 20,
                    23, 310, (i % 2 == 0 ? -10.5 : 10.5), 8, -3 + (i / 2) * 6,
                    "#ff3d81", 90));
        }
        for (int i = 0; i < 4; i++) {
            fixtures.add(fixture(stage.getId(), "LB-D" + (i + 1), FixtureType.LED_BAR, 4, 1 + i * 40,
                    12, 140, -5 + i * 3.4, 0.6, 6, "#5cf2a4", 55));
        }
        fixtures.add(fixture(stage.getId(), "STROBE-1", FixtureType.STROBE, 5, 1, 8, 600,
                0, 9, 1, "#ffffff", 100));
        return fixtureRepository.saveAll(fixtures);
    }

    private LightingFixture fixture(UUID stageId, String name, FixtureType type, int universe, int address,
                                    int channelCount, int watts, double x, double y, double z,
                                    String color, int intensity) {
        LightingFixture fixture = new LightingFixture();
        fixture.setStageId(stageId);
        fixture.setName(name);
        fixture.setManufacturer("Astral Works");
        fixture.setModel(type.name().toLowerCase().replace('_', '-') + "-x");
        fixture.setFixtureType(type);
        fixture.setDmxUniverse(universe);
        fixture.setDmxAddress(address);
        fixture.setChannelCount(channelCount);
        fixture.setPowerWatts(watts);
        fixture.setPositionX(x);
        fixture.setPositionY(y);
        fixture.setPositionZ(z);
        fixture.setRotationDegrees(universe % 2 == 0 ? 12.0 : -12.0);
        fixture.setColorHex(color);
        fixture.setIntensity(intensity);
        fixture.setPanDegrees(universe % 2 == 0 ? 15.0 : -15.0);
        fixture.setTiltDegrees(-35.0);
        fixture.setZoomDegrees(type == FixtureType.BEAM ? 8.0 : 22.0);
        fixture.setActive(true);
        return fixture;
    }

    private void seedPresets(Stage stage, List<LightingFixture> fixtures) {
        presetRepository.save(preset(stage, "Neon Skyline Opening", "#7c5cff",
                "Wide violet and cyan opening look with front truss at 80%.", fixtures, 80));
        presetRepository.save(preset(stage, "Deep Cyan Wash", "#22d3ee",
                "Immersive mid-blue wash for atmospheric transitions.", fixtures, 45));
        presetRepository.save(preset(stage, "Crimson Impact", "#ff3d81",
                "High-impact beam drop for the Act II reveal.", fixtures, 100));
        presetRepository.save(preset(stage, "Blackout", "#000000",
                "Full concert blackout with work-light safety exception.", fixtures, 0));
    }

    private LightingPreset preset(Stage stage, String name, String color, String description,
                                  List<LightingFixture> fixtures, int intensity) {
        LightingPreset preset = new LightingPreset();
        preset.setStageId(stage.getId());
        preset.setName(name);
        preset.setDescription(description);
        preset.setColorHex(color);
        preset.setFavorite(!"Blackout".equals(name));
        Map<String, Object> states = new LinkedHashMap<>();
        for (LightingFixture fixture : fixtures) {
            states.put(fixture.getId().toString(), Map.of(
                    "intensity", intensity,
                    "colorHex", color,
                    "pan", fixture.getPanDegrees(),
                    "tilt", fixture.getTiltDegrees()));
        }
        preset.setConfigJson(json(Map.of("fixtureStates", states, "fadeSeconds", 2.5,
                "simulation", true)));
        preset.setCreatedBy("lighting@stagecraft.io");
        return preset;
    }

    private List<Vendor> seedVendors() {
        return List.of(
                vendorRepository.save(vendor("Lumina Rentals", VendorCategory.LIGHTING, "Ava Sable", 4.8)),
                vendorRepository.save(vendor("Pulse Audio Group", VendorCategory.SOUND, "Marco Ryne", 4.6)),
                vendorRepository.save(vendor("Gantry Stage Systems", VendorCategory.STAGING, "Jules Park", 4.9)),
                vendorRepository.save(vendor("Vector Visuals", VendorCategory.VIDEO, "Nia Cole", 4.4)),
                vendorRepository.save(vendor("Nightline Logistics", VendorCategory.LOGISTICS, "Oren Tal", 4.2)));
    }

    private Vendor vendor(String name, VendorCategory category, String contact, double rating) {
        Vendor vendor = new Vendor();
        vendor.setName(name);
        vendor.setCategory(category);
        vendor.setContactName(contact);
        vendor.setEmail(contact.toLowerCase().replace(' ', '.') + "@" + name.toLowerCase().replace(" ", "") + ".com");
        vendor.setPhone("+1 512 555 0" + (100 + name.length()));
        vendor.setRating(rating);
        vendor.setActive(true);
        vendor.setPaymentTerms("NET 30");
        vendor.setNotes("Approved production vendor with active insurance certificate.");
        return vendor;
    }

    private List<CrewMember> seedCrew() {
        List<CrewMember> crew = new ArrayList<>();
        crew.add(crew("Nova Reyes", CrewRole.STAGE_MANAGER, 95, "Show calling, cue discipline, union coordination", "#5cf2a4"));
        crew.add(crew("Kai Lumen", CrewRole.LIGHTING, 120, "GrandMA3, moving lights, timecode", "#ff3d81"));
        crew.add(crew("Sana Ito", CrewRole.LIGHTING, 88, "Followspot, conventional rigging", "#ff3d81"));
        crew.add(crew("Dax Mercer", CrewRole.SOUND, 105, "Dante, line array design, broadcast mix", "#22d3ee"));
        crew.add(crew("Iris Bloom", CrewRole.VIDEO, 110, "LED processing, disguise, playback", "#7c5cff"));
        crew.add(crew("Theo Nash", CrewRole.RIGGING, 130, "Arena rigging, ETCP certified", "#ffb020"));
        crew.add(crew("Mara Quinn", CrewRole.CAMERA, 92, "Camera operator, jib, robotic tracking", "#a78bfa"));
        crew.add(crew("Felix Orr", CrewRole.SAFETY, 85, "Risk assessment, fire watch, egress", "#ffb020"));
        crew.add(crew("Leah Vance", CrewRole.COSTUME, 70, "Quick change, wardrobe supervision", "#f472b6"));
        crew.add(crew("Rio Chen", CrewRole.PRODUCTION_ASSISTANT, 55, "Runner, artist liaison", "#60a5fa"));
        crew.add(crew("Odin Vale", CrewRole.SOUND, 98, "FOH mix, RF coordination", "#22d3ee"));
        crew.add(crew("Tess Arlo", CrewRole.PRODUCTION_ASSISTANT, 55, "Stage deck, cue sheets", "#60a5fa"));
        return crewRepository.saveAll(crew);
    }

    private CrewMember crew(String name, CrewRole role, int rate, String skills, String color) {
        CrewMember member = new CrewMember();
        member.setFullName(name);
        member.setEmail(name.toLowerCase().replace(' ', '.') + "@stagecraft.io");
        member.setPhone("+1 512 555 01" + (10 + name.length()));
        member.setRole(role);
        member.setSkills(skills);
        member.setHourlyRate(BigDecimal.valueOf(rate));
        member.setActive(true);
        member.setCity(List.of("Austin", "London", "Berlin").get(name.length() % 3));
        member.setAvatarColor(color);
        member.setYearsExperience(4 + name.length() % 12);
        member.setUnionAffiliation("IATSE Local 205");
        member.setAvailabilityJson(json(Map.of("mon", true, "tue", true, "wed", true, "thu", true,
                "fri", true, "sat", true, "sun", false)));
        return member;
    }

    private List<ShowProduction> seedProductions(List<Venue> venues, List<Stage> stages) {
        List<ShowProduction> productions = new ArrayList<>();
        productions.add(production("AURORA: Neon Skyline Tour", "AUR-26", "Nebula Live Presents",
                venues.get(0).getId(), stages.get(0).getId(), LocalDate.now().plusDays(30),
                LocalDate.now().plusDays(33), ProductionStatus.REHEARSAL, 1250000, "#7c5cff",
                "A cinematic arena experience in three acts."));
        productions.add(production("Midnight Circuit", "MID-26", "Circuit Collective",
                venues.get(0).getId(), stages.get(1).getId(), LocalDate.now().plusDays(75),
                LocalDate.now().plusDays(76), ProductionStatus.PLANNING, 680000, "#22d3ee",
                "A laser-driven electronic music residency."));
        productions.add(production("Velvet Static", "VEL-26", "Nocturne House",
                venues.get(1).getId(), stages.get(2).getId(), LocalDate.now().plusDays(18),
                LocalDate.now().plusDays(20), ProductionStatus.APPROVED, 310000, "#ff3d81",
                "A slow-burning theatrical study in light and silence."));
        productions.add(production("Lumen Festival", "LUM-25", "Helix Live",
                venues.get(0).getId(), stages.get(1).getId(), LocalDate.now().minusDays(120),
                LocalDate.now().minusDays(118), ProductionStatus.COMPLETED, 540000, "#ffb020",
                "The closing night of the 2025 Lumen electronic festival."));
        return productionRepository.saveAll(productions);
    }

    private ShowProduction production(String name, String code, String client, UUID venueId, UUID stageId,
                                      LocalDate start, LocalDate end, ProductionStatus status,
                                      double contract, String accent, String tagline) {
        ShowProduction production = new ShowProduction();
        production.setName(name);
        production.setCode(code);
        production.setClient(client);
        production.setVenueId(venueId);
        production.setStageId(stageId);
        production.setStartDate(start);
        production.setEndDate(end);
        production.setStatus(status);
        production.setDescription(tagline + " Managed end-to-end inside Stagecraft Intelligence with technical, crew, "
                + "safety and financial workflows.");
        production.setTechnicalDirector("Dorian Vale");
        production.setProducerEmail("producer@stagecraft.io");
        production.setContractValue(BigDecimal.valueOf(contract));
        production.setAccentColor(accent);
        production.setHeroTagline(tagline);
        production.setRegion("us-east");
        return production;
    }

    private void seedTimelinesAndCues(List<ShowProduction> productions) {
        ShowProduction aurora = productions.get(0);
        ProductionTimeline timeline = timeline(aurora, "AURORA show timeline", 1, TimelineStatus.APPROVED,
                "Approved rehearsal timeline for the arena run.", 0);
        String[] names = {"Prelude: Signal", "Act I: Neon Skyline", "Interlude: Static Rain",
                "Act II: Orbital", "Cue Storm", "Act III: Aurora", "Encore: Afterglow",
                "Finale: Blackout", "Load-out Test"};
        SceneType[] types = {SceneType.PERFORMANCE, SceneType.PERFORMANCE, SceneType.TRANSITION,
                SceneType.PERFORMANCE, SceneType.TECHNICAL, SceneType.PERFORMANCE,
                SceneType.PERFORMANCE, SceneType.TRANSITION, SceneType.TECHNICAL};
        int[] durations = {180, 510, 150, 600, 90, 540, 420, 120, 300};
        String[] colors = {"#7c5cff", "#22d3ee", "#ff3d81", "#22d3ee", "#ffb020",
                "#7c5cff", "#5cf2a4", "#ff3d81", "#94a3b8"};
        List<ProductionScene> scenes = new ArrayList<>();
        int offset = 0;
        for (int i = 0; i < names.length; i++) {
            ProductionScene scene = new ProductionScene();
            scene.setTimelineId(timeline.getId());
            scene.setProductionId(aurora.getId());
            scene.setName(names[i]);
            scene.setSceneType(types[i]);
            scene.setOrderIndex(i);
            scene.setStartOffsetSeconds(offset);
            scene.setDurationSeconds(durations[i]);
            scene.setStageCueColor(colors[i]);
            if (!scenes.isEmpty() && i != 2) {
                scene.setDependencyIds(scenes.get(i - 1).getId().toString());
            }
            scene.setNotes(i == 4 ? "High-density cue sequence. Requires technical approval before rehearsal lock."
                    : "Rehearsed with full stage and lighting crew.");
            scenes.add(sceneRepository.save(scene));
            offset += durations[i];
        }

        List<LightingFixture> fixtures = fixtureRepository.findByStageIdOrderByNameAsc(aurora.getStageId());
        String[] cueLabels = {"House to half", "Prelude wash", "Neon drop", "Orbital blackout",
                "Cue storm chase", "Aurora reveal", "Encore gold", "Afterglow fade",
                "Safety work light", "Final blackout", "B-stage crossfade", "Laser inhale",
                "Crowd blinders", "Post-show preset"};
        for (int i = 0; i < cueLabels.length; i++) {
            LightingCue cue = new LightingCue();
            cue.setProductionId(aurora.getId());
            cue.setSceneId(scenes.get(Math.min(scenes.size() - 1, i * scenes.size() / cueLabels.length)).getId());
            cue.setCueNumber((double) (i + 1));
            cue.setLabel(cueLabels[i]);
            cue.setFadeInSeconds(i % 3 == 0 ? 0.5 : 2.5);
            cue.setFadeOutSeconds(i % 4 == 0 ? 0.5 : 3.0);
            cue.setNotes("Simulation-only preview state. Validate DMX and power with the venue.");
            cue.setApproved(i < 10);
            if (i < 10) {
                cue.setApprovedBy("Dorian Vale");
                cue.setApprovedAt(Instant.now().minus(2, ChronoUnit.DAYS));
            }
            cue.setCreatedBy("lighting@stagecraft.io");
            Map<String, Object> states = new LinkedHashMap<>();
            for (int f = 0; f < Math.min(fixtures.size(), 12); f++) {
                states.put(fixtures.get(f).getId().toString(), Map.of(
                        "intensity", i == 9 ? 0 : 40 + (f * 5 + i * 3) % 60,
                        "colorHex", colors[i % colors.length],
                        "pan", fixtures.get(f).getPanDegrees(),
                        "tilt", fixtures.get(f).getTiltDegrees()));
            }
            cue.setStateJson(json(Map.of("fixtureStates", states, "simulation", true,
                    "disclaimer", "Simulation preview only - not a validated photometric calculation.")));
            cueRepository.save(cue);
        }

        ShowProduction midnight = productions.get(1);
        ProductionTimeline midTimeline = timeline(midnight, "Midnight Circuit draft timeline", 1,
                TimelineStatus.DRAFT, "First pass with DJ booth and laser positions.", 0);
        String[] midNames = {"Doors: Low Pulse", "Set I: Circuit", "Laser Interlude", "Set II: Overdrive", "Reset"};
        int[] midDurations = {300, 900, 240, 900, 180};
        int midOffset = 0;
        for (int i = 0; i < midNames.length; i++) {
            ProductionScene scene = new ProductionScene();
            scene.setTimelineId(midTimeline.getId());
            scene.setProductionId(midnight.getId());
            scene.setName(midNames[i]);
            scene.setSceneType(i == 2 ? SceneType.TRANSITION : SceneType.PERFORMANCE);
            scene.setOrderIndex(i);
            scene.setStartOffsetSeconds(midOffset);
            scene.setDurationSeconds(midDurations[i]);
            scene.setStageCueColor("#22d3ee");
            sceneRepository.save(scene);
            midOffset += midDurations[i];
        }

        ShowProduction velvet = productions.get(2);
        ProductionTimeline velvetTimeline = timeline(velvet, "Velvet Static performance timeline", 1,
                TimelineStatus.APPROVED, "Theatre run timeline with proscenium masking.", 0);
        String[] velvetNames = {"House Open", "Prologue: Static", "Act I: Silhouette", "Intermission", "Act II: Velvet", "Curtain"};
        int[] velvetDurations = {600, 420, 1500, 900, 1500, 300};
        int velvetOffset = 0;
        for (int i = 0; i < velvetNames.length; i++) {
            ProductionScene scene = new ProductionScene();
            scene.setTimelineId(velvetTimeline.getId());
            scene.setProductionId(velvet.getId());
            scene.setName(velvetNames[i]);
            scene.setSceneType(i == 3 ? SceneType.INTERMISSION : SceneType.PERFORMANCE);
            scene.setOrderIndex(i);
            scene.setStartOffsetSeconds(velvetOffset);
            scene.setDurationSeconds(velvetDurations[i]);
            scene.setStageCueColor("#ff3d81");
            sceneRepository.save(scene);
            velvetOffset += velvetDurations[i];
        }
    }

    private ProductionTimeline timeline(ShowProduction production, String name, int version,
                                        TimelineStatus status, String notes, int offset) {
        ProductionTimeline timeline = new ProductionTimeline();
        timeline.setProductionId(production.getId());
        timeline.setName(name);
        timeline.setRevision(version);
        timeline.setStatus(status);
        timeline.setNotes(notes);
        timeline.setStartOffsetSeconds(offset);
        timeline.setStartAt(production.getStartDate() == null ? Instant.now()
                : production.getStartDate().atStartOfDay().toInstant(java.time.ZoneOffset.UTC));
        timeline.setCreatedBy("producer@stagecraft.io");
        if (status == TimelineStatus.APPROVED) {
            timeline.setApprovedBy("Dorian Vale");
            timeline.setApprovedAt(Instant.now().minus(3, ChronoUnit.DAYS));
        }
        return timelineRepository.save(timeline);
    }

    private void seedRehearsals(List<ShowProduction> productions) {
        rehearsalRepository.save(rehearsal(productions.get(0), "Full technical rehearsal",
                Instant.now().plus(6, ChronoUnit.DAYS).plus(4, ChronoUnit.HOURS),
                Instant.now().plus(6, ChronoUnit.DAYS).plus(9, ChronoUnit.HOURS),
                "Helix Arena - Main Stage", RehearsalStatus.SCHEDULED,
                "Cue-to-cue with lighting, video and aerial rigging."));
        rehearsalRepository.save(rehearsal(productions.get(0), "Lighting focus session",
                Instant.now().plus(3, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS),
                Instant.now().plus(3, ChronoUnit.DAYS).plus(6, ChronoUnit.HOURS),
                "Helix Arena - Main Stage", RehearsalStatus.SCHEDULED,
                "Focus front truss and program cue stack."));
        rehearsalRepository.save(rehearsal(productions.get(1), "Midnight Circuit production sync",
                Instant.now().plus(12, ChronoUnit.DAYS).plus(3, ChronoUnit.HOURS),
                Instant.now().plus(12, ChronoUnit.DAYS).plus(5, ChronoUnit.HOURS),
                "Helix Arena - B Stage", RehearsalStatus.SCHEDULED,
                "Laser safety walkthrough and timecode test."));
        rehearsalRepository.save(rehearsal(productions.get(2), "Velvet Static dress rehearsal",
                Instant.now().plus(9, ChronoUnit.DAYS).plus(5, ChronoUnit.HOURS),
                Instant.now().plus(9, ChronoUnit.DAYS).plus(9, ChronoUnit.HOURS),
                "Nocturne Theatre - Proscenium", RehearsalStatus.SCHEDULED,
                "Costume, masking and curtain call timing."));
    }

    private Rehearsal rehearsal(ShowProduction production, String title, Instant start, Instant end,
                                String location, RehearsalStatus status, String agenda) {
        Rehearsal rehearsal = new Rehearsal();
        rehearsal.setProductionId(production.getId());
        rehearsal.setTitle(title);
        rehearsal.setStartTime(start);
        rehearsal.setEndTime(end);
        rehearsal.setLocation(location);
        rehearsal.setStatus(status);
        rehearsal.setAgenda(agenda);
        rehearsal.setNotes("Bring approved show paperwork and safety briefing sign-off.");
        return rehearsal;
    }

    private void seedAssignments(List<ShowProduction> productions, List<CrewMember> crew) {
        ShowProduction aurora = productions.get(0);
        String[] tasks = {"Show caller", "Lead lighting operator", "Followspot", "FOH engineer",
                "LED playback", "Rigging lead", "Camera operator", "Safety officer",
                "Wardrobe supervisor", "Artist liaison"};
        for (int i = 0; i < tasks.length; i++) {
            CrewAssignment assignment = new CrewAssignment();
            assignment.setCrewMemberId(crew.get(i).getId());
            assignment.setProductionId(aurora.getId());
            assignment.setTaskTitle(tasks[i]);
            assignment.setRole(crew.get(i).getRole());
            assignment.setShiftStart(Instant.now().plus(30 + i % 3, ChronoUnit.DAYS)
                    .minus(Instant.now().getEpochSecond() % 2, ChronoUnit.HOURS));
            assignment.setShiftEnd(assignment.getShiftStart().plus(10, ChronoUnit.HOURS));
            assignment.setStatus(i < 4 ? AssignmentStatus.CONFIRMED : AssignmentStatus.ASSIGNED);
            assignment.setNotes("Report 30 minutes before call for safety briefing.");
            assignmentRepository.save(assignment);
        }
    }

    private List<EquipmentAsset> seedEquipment(List<Vendor> vendors) {
        List<EquipmentAsset> assets = new ArrayList<>();
        assets.add(equipment("Astral MH-380 Moving Head", EquipmentCategory.LIGHTING, "AW-MH-380-001",
                "Astral Works", "MH-380", EquipmentCondition.EXCELLENT, EquipmentStatus.AVAILABLE, 145, 4200));
        assets.add(equipment("Astral MH-380 Moving Head", EquipmentCategory.LIGHTING, "AW-MH-380-002",
                "Astral Works", "MH-380", EquipmentCondition.GOOD, EquipmentStatus.ALLOCATED, 145, 4200));
        assets.add(equipment("Vector Beam 230", EquipmentCategory.LIGHTING, "VV-BM-230-014",
                "Vector Visuals", "Beam 230", EquipmentCondition.GOOD, EquipmentStatus.ALLOCATED, 120, 3100));
        assets.add(equipment("Lumen Wash 19x40", EquipmentCategory.LIGHTING, "LW-1940-221",
                "Lumina", "Wash 19x40", EquipmentCondition.EXCELLENT, EquipmentStatus.AVAILABLE, 90, 2400));
        assets.add(equipment("Core LED Panel P3.9", EquipmentCategory.LED_DISPLAY, "LED-P39-042",
                "Core Screen", "P3.9", EquipmentCondition.EXCELLENT, EquipmentStatus.AVAILABLE, 210, 5400));
        assets.add(equipment("Core LED Panel P3.9", EquipmentCategory.LED_DISPLAY, "LED-P39-043",
                "Core Screen", "P3.9", EquipmentCondition.FAIR, EquipmentStatus.IN_MAINTENANCE, 210, 5400));
        assets.add(equipment("Nova Line Array", EquipmentCategory.SOUND, "NA-LA-112-07",
                "Nova Audio", "LA-112", EquipmentCondition.EXCELLENT, EquipmentStatus.AVAILABLE, 260, 8800));
        assets.add(equipment("Nova Sub Array", EquipmentCategory.SOUND, "NA-SUB-218-03",
                "Nova Audio", "SUB-218", EquipmentCondition.GOOD, EquipmentStatus.ALLOCATED, 180, 6200));
        assets.add(equipment("Dante Stage Box 24x12", EquipmentCategory.SOUND, "DX-SB-2412-09",
                "Dax Digital", "SB-24x12", EquipmentCondition.GOOD, EquipmentStatus.AVAILABLE, 60, 1900));
        assets.add(equipment("Gantry 12m Box Truss", EquipmentCategory.STAGE_STRUCTURE, "GS-TR-12-04",
                "Gantry", "Box 12m", EquipmentCondition.GOOD, EquipmentStatus.ALLOCATED, 130, 3600));
        assets.add(equipment("Gantry 8m Box Truss", EquipmentCategory.STAGE_STRUCTURE, "GS-TR-08-11",
                "Gantry", "Box 8m", EquipmentCondition.EXCELLENT, EquipmentStatus.AVAILABLE, 95, 2500));
        assets.add(equipment("Stage Riser 2x1m", EquipmentCategory.STAGE_STRUCTURE, "GS-RS-21-021",
                "Gantry", "Riser 2x1", EquipmentCondition.FAIR, EquipmentStatus.AVAILABLE, 35, 900));
        assets.add(equipment("Blackmagic Camera 6K", EquipmentCategory.CAMERA, "BM-6K-771",
                "Blackmagic", "URSA 6K", EquipmentCondition.EXCELLENT, EquipmentStatus.ALLOCATED, 190, 4300));
        assets.add(equipment("Sony Broadcast Camera", EquipmentCategory.CAMERA, "SN-BC-552",
                "Sony", "HDC-3500", EquipmentCondition.GOOD, EquipmentStatus.AVAILABLE, 240, 7200));
        assets.add(equipment("Disguise Media Server", EquipmentCategory.VIDEO, "DG-MS-330",
                "Disguise", "vx4", EquipmentCondition.EXCELLENT, EquipmentStatus.AVAILABLE, 320, 12000));
        assets.add(equipment("Barco 20K Projector", EquipmentCategory.VIDEO, "BR-20K-118",
                "Barco", "UDX-20K", EquipmentCondition.FAIR, EquipmentStatus.IN_MAINTENANCE, 275, 9500));
        assets.add(equipment("Cat6a Cable 50m", EquipmentCategory.CABLE, "CB-6A-50-401",
                "Nightline", "Cat6a 50m", EquipmentCondition.GOOD, EquipmentStatus.AVAILABLE, 8, 120));
        assets.add(equipment("Socapex 12-way 20m", EquipmentCategory.CABLE, "CB-SX-12-220",
                "Nightline", "Socapex 20m", EquipmentCondition.GOOD, EquipmentStatus.AVAILABLE, 18, 340));
        assets.add(equipment("DMX Opto Splitter", EquipmentCategory.ACCESSORY, "DX-OP-8-015",
                "Dax Digital", "OP-8", EquipmentCondition.EXCELLENT, EquipmentStatus.AVAILABLE, 22, 460));
        assets.add(equipment("Hazer Pro", EquipmentCategory.ACCESSORY, "HZ-PR-008",
                "Atmos", "Hazer Pro", EquipmentCondition.GOOD, EquipmentStatus.ALLOCATED, 45, 850));
        assets.add(equipment("Followspot 2K", EquipmentCategory.LIGHTING, "FS-2K-003",
                "Astral Works", "FS-2K", EquipmentCondition.POOR, EquipmentStatus.IN_MAINTENANCE, 110, 2600));
        assets.add(equipment("Wireless RF Mic Set", EquipmentCategory.SOUND, "RF-MC-120",
                "Nova Audio", "RF-120", EquipmentCondition.EXCELLENT, EquipmentStatus.AVAILABLE, 55, 1500));
        assets.add(equipment("Robe LED Wash 12", EquipmentCategory.LIGHTING, "RB-LW-12-330",
                "Robe", "LEDWash 12", EquipmentCondition.GOOD, EquipmentStatus.RENTED_OUT, 85, 2200));
        assets.add(equipment("Festoon String 25m", EquipmentCategory.LIGHTING, "FS-ST-25-009",
                "Lumina", "Festoon 25m", EquipmentCondition.GOOD, EquipmentStatus.AVAILABLE, 12, 260));

        List<EquipmentAsset> saved = new ArrayList<>();
        for (EquipmentAsset asset : assets) {
            if (asset.getStatus() == EquipmentStatus.RENTED_OUT) {
                asset.setVendorId(vendors.get(0).getId());
                asset.setRentalStart(Instant.now().minus(5, ChronoUnit.DAYS));
                asset.setRentalEnd(Instant.now().plus(5, ChronoUnit.DAYS));
            }
            saved.add(equipmentRepository.save(asset));
        }
        return saved;
    }

    private EquipmentAsset equipment(String name, EquipmentCategory category, String serial,
                                     String manufacturer, String model, EquipmentCondition condition,
                                     EquipmentStatus status, double dailyRate, double cost) {
        EquipmentAsset asset = new EquipmentAsset();
        asset.setName(name);
        asset.setCategory(category);
        asset.setSerialNumber(serial);
        asset.setManufacturer(manufacturer);
        asset.setModel(model);
        asset.setPurchaseDate(LocalDate.now().minusDays(300 + Math.abs(serial.hashCode() % 900)));
        asset.setPurchaseCost(BigDecimal.valueOf(cost));
        asset.setReplacementValue(BigDecimal.valueOf(cost * 1.2));
        asset.setCondition(condition);
        asset.setStatus(status);
        asset.setDailyRate(BigDecimal.valueOf(dailyRate));
        asset.setLocation("Warehouse " + List.of("A", "B", "C").get(Math.abs(serial.hashCode()) % 3));
        asset.setLastServicedAt(Instant.now().minus(40 + Math.abs(serial.hashCode() % 120), ChronoUnit.DAYS));
        asset.setNextServiceDue(Instant.now().plus(60 - Math.abs(serial.hashCode() % 90), ChronoUnit.DAYS));
        asset.setImageColor(category == EquipmentCategory.LIGHTING ? "#ff3d81" : "#22d3ee");
        asset.setNotes("Tracked production inventory. Verify serial before dispatch.");
        return asset;
    }

    private void seedMaintenance(List<EquipmentAsset> equipment, List<Vendor> vendors) {
        MaintenanceRecord completed = maintenance(equipment.get(0), MaintenanceType.PREVENTIVE,
                MaintenanceStatus.COMPLETED, "Annual optical cleaning and fan service.",
                180, 2.5, vendors.get(0));
        completed.setPerformedAt(Instant.now().minus(35, ChronoUnit.DAYS));
        completed.setNextDueAt(Instant.now().plus(330, ChronoUnit.DAYS));
        maintenanceRepository.save(completed);

        MaintenanceRecord repair = maintenance(equipment.get(5), MaintenanceType.REPAIR,
                MaintenanceStatus.IN_PROGRESS, "Replace failed power supply module in LED panel.",
                420, 6.0, vendors.get(3));
        repair.setPerformedAt(Instant.now().minus(1, ChronoUnit.DAYS));
        maintenanceRepository.save(repair);

        MaintenanceRecord calibration = maintenance(equipment.get(15), MaintenanceType.CALIBRATION,
                MaintenanceStatus.SCHEDULED, "Projector color calibration and lens alignment.",
                650, 4.0, vendors.get(3));
        calibration.setPerformedAt(Instant.now().plus(3, ChronoUnit.DAYS));
        maintenanceRepository.save(calibration);

        MaintenanceRecord softbox = maintenance(equipment.get(20), MaintenanceType.REPAIR,
                MaintenanceStatus.COMPLETED, "Replaced followspot iris and repaired yoke.",
                310, 3.0, vendors.get(0));
        softbox.setPerformedAt(Instant.now().minus(70, ChronoUnit.DAYS));
        maintenanceRepository.save(softbox);

        MaintenanceRecord inspection = maintenance(equipment.get(9), MaintenanceType.INSPECTION,
                MaintenanceStatus.COMPLETED, "Truss crack inspection and load tag renewal.",
                120, 1.0, vendors.get(2));
        inspection.setPerformedAt(Instant.now().minus(20, ChronoUnit.DAYS));
        maintenanceRepository.save(inspection);

        MaintenanceRecord overdue = maintenance(equipment.get(2), MaintenanceType.INSPECTION,
                MaintenanceStatus.OVERDUE, "Five-year electrical safety test.",
                240, 1.5, vendors.get(0));
        overdue.setPerformedAt(Instant.now().minus(400, ChronoUnit.DAYS));
        maintenanceRepository.save(overdue);
    }

    private MaintenanceRecord maintenance(EquipmentAsset asset, MaintenanceType type, MaintenanceStatus status,
                                          String description, double cost, double downtime, Vendor vendor) {
        MaintenanceRecord record = new MaintenanceRecord();
        record.setEquipmentId(asset.getId());
        record.setType(type);
        record.setStatus(status);
        record.setDescription(description);
        record.setCost(BigDecimal.valueOf(cost));
        record.setDowntimeHours(downtime);
        record.setVendorId(vendor.getId());
        record.setPerformedBy(vendor.getContactName());
        record.setCertificateRef("CERT-" + Math.abs(description.hashCode() % 100000));
        return record;
    }

    private void seedBudgets(List<ShowProduction> productions) {
        budget(productions.get(0), "AURORA arena budget", 2, BudgetStatus.APPROVED,
                185000, 210000, 62000, 48000, 168000, 196000, 51000, 37000, 8.0);
        budget(productions.get(1), "Midnight Circuit budget", 1, BudgetStatus.SUBMITTED,
                96000, 78000, 24000, 18000, 42000, 36000, 12000, 7000, 10.0);
        budget(productions.get(2), "Velvet Static budget", 1, BudgetStatus.APPROVED,
                42000, 66000, 12000, 15000, 39000, 62000, 9000, 11000, 6.0);
        budget(productions.get(3), "Lumen Festival budget", 3, BudgetStatus.APPROVED,
                88000, 105000, 30000, 20000, 84000, 109000, 27000, 21500, 7.0);
    }

    private void budget(ShowProduction production, String name, int version, BudgetStatus status,
                        double pe, double pc, double pv, double po,
                        double ae, double ac, double av, double ao, double contingency) {
        ProductionBudget budget = new ProductionBudget();
        budget.setProductionId(production.getId());
        budget.setName(name);
        budget.setRevision(version);
        budget.setStatus(status);
        budget.setCurrency("USD");
        budget.setPlannedEquipment(BigDecimal.valueOf(pe));
        budget.setPlannedCrew(BigDecimal.valueOf(pc));
        budget.setPlannedVendor(BigDecimal.valueOf(pv));
        budget.setPlannedOther(BigDecimal.valueOf(po));
        budget.setActualEquipment(BigDecimal.valueOf(ae));
        budget.setActualCrew(BigDecimal.valueOf(ac));
        budget.setActualVendor(BigDecimal.valueOf(av));
        budget.setActualOther(BigDecimal.valueOf(ao));
        budget.setContingencyPercent(contingency);
        budget.setNotes("Budget tracks planned versus actuals with revision history and forecast.");
        budget.setCreatedBy("finance@stagecraft.io");
        if (status == BudgetStatus.APPROVED) {
            budget.setApprovedBy("Elio March");
        }
        budgetRepository.save(budget);
    }

    private List<SafetyInspection> seedSafety(List<Venue> venues, List<ShowProduction> productions) {
        List<SafetyInspection> inspections = new ArrayList<>();
        inspections.add(inspection(venues.get(0), productions.get(0), "Rigging load inspection",
                InspectionStatus.PASSED, RiskLevel.LOW, Instant.now().minus(8, ChronoUnit.DAYS),
                "Truss, motors and rigging points verified by ETCP certified rigger."));
        inspections.add(inspection(venues.get(0), productions.get(0), "Electrical distribution audit",
                InspectionStatus.CONDITIONAL, RiskLevel.MEDIUM, Instant.now().minus(2, ChronoUnit.DAYS),
                "One distro requires replacement breaker before load-in."));
        inspections.add(inspection(venues.get(0), productions.get(1), "Laser safety review",
                InspectionStatus.SCHEDULED, RiskLevel.HIGH, Instant.now().plus(10, ChronoUnit.DAYS),
                "Laser variance documentation pending review."));
        inspections.add(inspection(venues.get(1), productions.get(2), "Fire safety walkthrough",
                InspectionStatus.PASSED, RiskLevel.LOW, Instant.now().minus(14, ChronoUnit.DAYS),
                "Egress routes and extinguishers verified."));
        inspections.add(inspection(venues.get(1), productions.get(2), "Emergency egress drill",
                InspectionStatus.SCHEDULED, RiskLevel.MEDIUM, Instant.now().plus(5, ChronoUnit.DAYS),
                "Coordinate with venue front-of-house team."));
        return inspections;
    }

    private SafetyInspection inspection(Venue venue, ShowProduction production, String type,
                                        InspectionStatus status, RiskLevel risk, Instant scheduled, String findings) {
        SafetyInspection inspection = new SafetyInspection();
        inspection.setVenueId(venue.getId());
        inspection.setProductionId(production == null ? null : production.getId());
        inspection.setInspectionType(type);
        inspection.setScheduledAt(scheduled);
        inspection.setCompletedAt(status == InspectionStatus.PASSED || status == InspectionStatus.CONDITIONAL
                ? scheduled : null);
        inspection.setInspectorName("Sable Orin");
        inspection.setStatus(status);
        inspection.setRiskLevel(risk);
        inspection.setFindings(findings);
        inspection.setChecklistJson(json(Map.of(
                "items", List.of(
                        Map.of("label", "Rigging points", "result", "PASS"),
                        Map.of("label", "Power distribution", "result", status == InspectionStatus.CONDITIONAL ? "ATTENTION" : "PASS"),
                        Map.of("label", "Egress routes", "result", "PASS"),
                        Map.of("label", "Fire extinguishers", "result", "PASS")),
                "note", "Internal record only - does not replace professional safety assessments.")));
        if (status == InspectionStatus.PASSED) {
            inspection.setApprovedBy("Sable Orin");
            inspection.setApprovedAt(scheduled.plus(1, ChronoUnit.HOURS));
        }
        return inspectionRepository.save(inspection);
    }

    private void seedIncidentsAndRisks(List<Venue> venues, List<ShowProduction> productions) {
        Venue nebula = venues.get(0);
        Venue helix = venues.get(1);

        IncidentRecord rigging = new IncidentRecord();
        rigging.setVenueId(nebula.getId());
        rigging.setProductionId(productions.get(0).getId());
        rigging.setOccurredAt(Instant.now().minus(5, ChronoUnit.DAYS));
        rigging.setReportedBy("Nova Reyes");
        rigging.setSeverity(IncidentSeverity.HIGH);
        rigging.setCategory("RIGGING");
        rigging.setDescription("Unexpected movement detected on stage-left truss motor during load-in rehearsal.");
        rigging.setActionsTaken("Suspended motor use, installed redundant safety chain, rigging team re-inspected all points.");
        rigging.setStatus(IncidentStatus.INVESTIGATING);
        rigging.setAssignedTo("Sable Orin");
        rigging.setLocationDetail("Stage left, truss position 4");
        incidentRepository.save(rigging);

        IncidentRecord electrical = new IncidentRecord();
        electrical.setVenueId(nebula.getId());
        electrical.setProductionId(productions.get(1).getId());
        electrical.setOccurredAt(Instant.now().minus(2, ChronoUnit.DAYS));
        electrical.setReportedBy("Dax Mercer");
        electrical.setSeverity(IncidentSeverity.MEDIUM);
        electrical.setCategory("ELECTRICAL");
        electrical.setDescription("Distro B tripped twice under full LED wall load during tech rehearsal.");
        electrical.setActionsTaken("Reduced LED wall load to 80% and scheduled breaker replacement.");
        electrical.setStatus(IncidentStatus.OPEN);
        electrical.setAssignedTo("Theo Nash");
        electrical.setLocationDetail("Stage right power bay");
        incidentRepository.save(electrical);

        IncidentRecord weather = new IncidentRecord();
        weather.setVenueId(helix.getId());
        weather.setProductionId(productions.get(2).getId());
        weather.setOccurredAt(Instant.now().minus(20, ChronoUnit.DAYS));
        weather.setReportedBy("Iris Bloom");
        weather.setSeverity(IncidentSeverity.LOW);
        weather.setCategory("WEATHER");
        weather.setDescription("High winds delayed outdoor LED wall assembly by two hours.");
        weather.setActionsTaken("Paused rigging, monitored wind gauge, resumed once gusts dropped below threshold.");
        weather.setStatus(IncidentStatus.CLOSED);
        weather.setResolutionNotes("Assembly completed with no damage; load-in schedule adjusted.");
        weather.setClosedAt(Instant.now().minus(19, ChronoUnit.DAYS));
        weather.setAssignedTo("Nova Reyes");
        weather.setLocationDetail("Loading dock and outdoor stage");
        incidentRepository.save(weather);

        riskRepository.save(risk(nebula, productions.get(0), "Overhead truss motor failure", "RIGGING", 3, 5,
                "Redundant safety chains, daily motor inspection, load monitoring.", "Sable Orin",
                RiskStatus.OPEN, 3));
        riskRepository.save(risk(nebula, productions.get(1), "Power overload on LED wall circuit", "ELECTRICAL", 4, 4,
                "Replace breaker, balance load across distros, thermal monitoring.", "Theo Nash",
                RiskStatus.MITIGATED, 7));
        riskRepository.save(risk(nebula, productions.get(0), "Crowd surge at general admission barrier", "CROWD", 2, 5,
                "Barrier load rating review, steward briefing, capacity monitoring.", "Nova Reyes",
                RiskStatus.OPEN, 10));
        riskRepository.save(risk(helix, productions.get(2), "Severe weather during outdoor load-in", "WEATHER", 3, 4,
                "Wind-gauge hold points, weather window planning, rapid-deploy covers.", "Rhea Vale",
                RiskStatus.ACCEPTED, 14));
        riskRepository.save(risk(helix, productions.get(2), "Laser variance documentation gap", "LASER", 2, 5,
                "File variance package, interlock verification, operator certification.", "Iris Bloom",
                RiskStatus.OPEN, 5));
    }

    private RiskEntry risk(Venue venue, ShowProduction production, String hazard, String category,
                           int likelihood, int impact, String mitigation, String owner,
                           RiskStatus status, int reviewInDays) {
        RiskEntry risk = new RiskEntry();
        risk.setVenueId(venue.getId());
        risk.setProductionId(production == null ? null : production.getId());
        risk.setHazard(hazard);
        risk.setCategory(category);
        risk.setLikelihood(likelihood);
        risk.setImpact(impact);
        risk.setMitigation(mitigation);
        risk.setOwner(owner);
        risk.setStatus(status);
        risk.setReviewDate(LocalDate.now().plusDays(reviewInDays));
        risk.setResidualNotes("Internal risk register entry. Does not replace a professional safety assessment.");
        return risk;
    }

    private void seedApprovals(List<ShowProduction> productions, List<SafetyInspection> inspections) {
        ApprovalRequest timelineApproval = new ApprovalRequest();
        timelineApproval.setEntityType("ProductionTimeline");
        timelineApproval.setEntityId(timelineRepository.findFirstByProductionIdOrderByRevisionDesc(
                productions.get(0).getId()).map(ProductionTimeline::getId).orElse(UUID.randomUUID()));
        timelineApproval.setType(ApprovalType.TECHNICAL);
        timelineApproval.setTitle("AURORA cue storm sequence - technical sign-off");
        timelineApproval.setRequestedBy("producer@stagecraft.io");
        timelineApproval.setStatus(ApprovalStatus.PENDING);
        timelineApproval.setProductionId(productions.get(0).getId());
        timelineApproval.setComment("Awaiting technical director review of high-density cue sequence.");
        approvalRepository.save(timelineApproval);

        ApprovalRequest budgetApproval = new ApprovalRequest();
        budgetApproval.setEntityType("ProductionBudget");
        budgetApproval.setEntityId(budgetRepository.findFirstByProductionIdOrderByRevisionDesc(
                productions.get(1).getId()).map(ProductionBudget::getId).orElse(UUID.randomUUID()));
        budgetApproval.setType(ApprovalType.BUDGET);
        budgetApproval.setTitle("Midnight Circuit budget revision");
        budgetApproval.setRequestedBy("finance@stagecraft.io");
        budgetApproval.setStatus(ApprovalStatus.PENDING);
        budgetApproval.setProductionId(productions.get(1).getId());
        approvalRepository.save(budgetApproval);

        ApprovalRequest productionApproval = new ApprovalRequest();
        productionApproval.setEntityType("ShowProduction");
        productionApproval.setEntityId(productions.get(2).getId());
        productionApproval.setType(ApprovalType.PRODUCTION);
        productionApproval.setTitle("Velvet Static final production approval");
        productionApproval.setRequestedBy("producer@stagecraft.io");
        productionApproval.setStatus(ApprovalStatus.PENDING);
        productionApproval.setProductionId(productions.get(2).getId());
        approvalRepository.save(productionApproval);

        ApprovalRequest inspectionApproval = new ApprovalRequest();
        inspectionApproval.setEntityType("SafetyInspection");
        inspectionApproval.setEntityId(inspections.get(1).getId());
        inspectionApproval.setType(ApprovalType.SAFETY);
        inspectionApproval.setTitle("Helix electrical distribution conditional approval");
        inspectionApproval.setRequestedBy("safety@stagecraft.io");
        inspectionApproval.setStatus(ApprovalStatus.PENDING);
        inspectionApproval.setProductionId(productions.get(0).getId());
        approvalRepository.save(inspectionApproval);
    }

    private void seedAiRecommendations(List<ShowProduction> productions) {
        AiRecommendation recommendation = new AiRecommendation();
        recommendation.setProductionId(productions.get(0).getId());
        recommendation.setKind("RESOURCE_PLAN");
        recommendation.setPrompt("Recommend crew and fixture allocation for the AURORA arena rehearsal.");
        recommendation.setRecommendationJson(json(Map.of(
                "lightingFixtures", 24,
                "crewMembers", 12,
                "suggestedCallSheets", List.of(
                        Map.of("day", "Focus", "crew", 8, "hours", 10),
                        Map.of("day", "Cue-to-cue", "crew", 12, "hours", 12)),
                "notes", "Balance rigging crew ahead of the cue storm sequence.")));
        recommendation.setRationale("Historical arena productions of similar complexity used 22-26 fixtures and "
                + "11-13 crew with two dedicated riggers. The high-density cue sequence warrants an extra lighting "
                + "technician during rehearsal.");
        recommendation.setModelName("stagecraft-resource-ridge-1.0");
        recommendation.setConfidence(0.87);
        recommendation.setRequestedBy("admin@stagecraft.io");
        recommendation.setStatus(AiRecommendationStatus.PENDING);
        aiRecommendationRepository.save(recommendation);

        AiRecommendation costRecommendation = new AiRecommendation();
        costRecommendation.setProductionId(productions.get(1).getId());
        costRecommendation.setKind("COST_FORECAST");
        costRecommendation.setPrompt("Predict final cost for Midnight Circuit based on current plan.");
        costRecommendation.setRecommendationJson(json(Map.of(
                "predictedCost", 642000,
                "range", List.of(608000, 681000),
                "largestDrivers", List.of("Laser system rental", "Extended crew overtime", "LED wall transport"))));
        costRecommendation.setRationale("Equipment-heavy electronic show with laser permitting costs and "
                + "two-night crew overtime. Forecast assumes current vendor rates and 10% contingency.");
        costRecommendation.setModelName("stagecraft-cost-torch-mlp-1.0");
        costRecommendation.setConfidence(0.82);
        costRecommendation.setRequestedBy("finance@stagecraft.io");
        costRecommendation.setStatus(AiRecommendationStatus.PENDING);
        aiRecommendationRepository.save(costRecommendation);
    }

    private void seedMedia(String tenantId, List<ShowProduction> productions) throws Exception {
        Path root = Paths.get(storageRoot).toAbsolutePath().normalize()
                .resolve(tenantId).resolve("image");
        Files.createDirectories(root);
        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg" width="1280" height="720" viewBox="0 0 1280 720">
                  <defs>
                    <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
                      <stop offset="0%" stop-color="#090b16"/>
                      <stop offset="55%" stop-color="#27145e"/>
                      <stop offset="100%" stop-color="#071a2e"/>
                    </linearGradient>
                    <radialGradient id="glow" cx="50%" cy="35%" r="55%">
                      <stop offset="0%" stop-color="#7c5cff" stop-opacity="0.85"/>
                      <stop offset="100%" stop-color="#7c5cff" stop-opacity="0"/>
                    </radialGradient>
                  </defs>
                  <rect width="1280" height="720" fill="url(#g)"/>
                  <rect width="1280" height="720" fill="url(#glow)"/>
                  <g stroke="#22d3ee" stroke-opacity="0.35">
                    <path d="M0 560 L1280 420" stroke-width="2"/>
                    <path d="M0 620 L1280 520" stroke-width="2"/>
                    <path d="M200 0 L520 720" stroke-width="1"/>
                    <path d="M420 0 L640 720" stroke-width="1"/>
                    <path d="M860 0 L700 720" stroke-width="1"/>
                  </g>
                  <text x="80" y="150" fill="#ffffff" font-family="Arial" font-size="26" letter-spacing="8">NEBULA LIVE</text>
                  <text x="78" y="330" fill="#ffffff" font-family="Arial" font-size="92" font-weight="bold">AURORA</text>
                  <text x="82" y="395" fill="#22d3ee" font-family="Arial" font-size="40" letter-spacing="6">NEON SKYLINE TOUR</text>
                  <text x="84" y="660" fill="#94a3b8" font-family="Arial" font-size="22">HELIX ARENA · AUSTIN · 2026</text>
                </svg>
                """;
        writeMediaFile(tenantId, root, "aurora-poster.svg", svg, MediaCategory.IMAGE,
                "image/svg+xml", "AURORA poster artwork", productions.get(0).getId());

        Path docDir = Paths.get(storageRoot).toAbsolutePath().normalize().resolve(tenantId).resolve("document");
        Files.createDirectories(docDir);
        String rider = """
                # AURORA: Neon Skyline Tour — Technical Rider (excerpt)

                ## Stage
                - 24m x 16m performance deck, 14m trim height
                - Dual truss grids, 18t rigging capacity
                - Center elevator and 6m drum riser

                ## Lighting
                - 8x moving heads (front truss)
                - 8x wash fixtures (mid truss)
                - 4x beam fixtures (side ladders)
                - 4x LED bars (deck edge)
                - GrandMA3 full-size console, timecode sync

                ## Video
                - 18m x 8m main LED wall (P3.9)
                - 2x 6m x 4m side screens
                - Disguise vx4 media server with backup

                ## Safety
                - ETCP rigging sign-off before load-in
                - Laser variance documentation for Act II
                - Fire watch during all rehearsals

                PREVIEW NOTICE: All lighting visuals in Stagecraft Intelligence are simulations,
                not validated photometric calculations. This rider is an internal planning document.
                """;
        writeMediaFile(tenantId, docDir, "aurora-technical-rider.md", rider, MediaCategory.DOCUMENT,
                "text/markdown", "Technical rider excerpt", productions.get(0).getId());

        Path modelDir = Paths.get(storageRoot).toAbsolutePath().normalize().resolve(tenantId).resolve("model");
        Files.createDirectories(modelDir);
        String gltf = sampleTriangleGltf();
        writeMediaFile(tenantId, modelDir, "stagecraft-prism.gltf", gltf, MediaCategory.MODEL,
                "model/gltf+json", "Sample importable GLTF triangle", null);
    }

    private void writeMediaFile(String tenantId, Path directory, String fileName, String content,
                                MediaCategory category, String contentType, String description, UUID entityId)
            throws Exception {
        Path path = directory.resolve(fileName);
        Files.writeString(path, content, StandardCharsets.UTF_8);
        String relative = Paths.get(storageRoot).toAbsolutePath().normalize().relativize(path)
                .toString().replace('\\', '/');
        MediaAsset media = new MediaAsset();
        media.setFileName(fileName);
        media.setOriginalName(fileName);
        media.setContentType(contentType);
        media.setSize((long) content.getBytes(StandardCharsets.UTF_8).length);
        media.setStorageKey(relative);
        media.setCategory(category);
        media.setEntityType(category == MediaCategory.MODEL ? "StageAsset" : "ShowProduction");
        media.setEntityId(entityId);
        media.setUploadedBy("admin@stagecraft.io");
        media.setChecksum("seed-" + Math.abs(fileName.hashCode()));
        media.setScanStatus("BASIC_VALIDATION_ONLY");
        media.setDescription(description);
        media.setTags(category.name().toLowerCase());
        mediaRepository.save(media);
    }

    private String sampleTriangleGltf() {
        ByteBuffer positions = ByteBuffer.allocate(36).order(ByteOrder.LITTLE_ENDIAN);
        positions.putFloat(0).putFloat(0).putFloat(0);
        positions.putFloat(1).putFloat(0).putFloat(0);
        positions.putFloat(0).putFloat(1).putFloat(0);
        ByteBuffer indices = ByteBuffer.allocate(6).order(ByteOrder.LITTLE_ENDIAN);
        indices.putShort((short) 0).putShort((short) 1).putShort((short) 2);
        byte[] buffer = new byte[42];
        System.arraycopy(positions.array(), 0, buffer, 0, 36);
        System.arraycopy(indices.array(), 0, buffer, 36, 6);
        String base64 = Base64.getEncoder().encodeToString(buffer);
        return json(Map.of(
                "asset", Map.of("version", "2.0", "generator", "Stagecraft Intelligence"),
                "scene", 0,
                "scenes", List.of(Map.of("nodes", List.of(0))),
                "nodes", List.of(Map.of("mesh", 0, "name", "SamplePrism")),
                "meshes", List.of(Map.of("primitives", List.of(Map.of(
                        "attributes", Map.of("POSITION", 0), "indices", 1, "mode", 4)))),
                "buffers", List.of(Map.of("byteLength", 42,
                        "uri", "data:application/octet-stream;base64," + base64)),
                "bufferViews", List.of(
                        Map.of("buffer", 0, "byteOffset", 0, "byteLength", 36, "target", 34962),
                        Map.of("buffer", 0, "byteOffset", 36, "byteLength", 6, "target", 34963)),
                "accessors", List.of(
                        Map.of("bufferView", 0, "componentType", 5126, "count", 3, "type", "VEC3",
                                "min", List.of(0, 0, 0), "max", List.of(1, 1, 0)),
                        Map.of("bufferView", 1, "componentType", 5123, "count", 3, "type", "SCALAR"))));
    }

    private void seedAudit(String tenantId) {
        String[][] entries = {
                {"LOGIN", "User", "admin@stagecraft.io", "SUCCESS"},
                {"UPDATE_PRODUCTION_STATUS", "ShowProduction", "producer@stagecraft.io", "SUCCESS"},
                {"APPROVE_LIGHTING_CUE", "LightingCue", "producer@stagecraft.io", "SUCCESS"},
                {"ALLOCATE_EQUIPMENT", "EquipmentAsset", "lighting@stagecraft.io", "SUCCESS"},
                {"SCHEDULE_INSPECTION", "SafetyInspection", "safety@stagecraft.io", "SUCCESS"},
                {"CREATE_BUDGET_REVISION", "ProductionBudget", "finance@stagecraft.io", "SUCCESS"},
                {"UPDATE_LAYOUT", "StageLayout", "lighting@stagecraft.io", "SUCCESS"},
                {"CREATE_CREW_ASSIGNMENT", "CrewAssignment", "crew@stagecraft.io", "SUCCESS"},
                {"SAVE_AI_RECOMMENDATION", "AiRecommendation", "producer@stagecraft.io", "SUCCESS"},
                {"UPLOAD_MEDIA", "MediaAsset", "admin@stagecraft.io", "SUCCESS"}
        };
        int minutes = 12;
        for (String[] entry : entries) {
            AuditLog log = new AuditLog();
            log.setTenantId(tenantId);
            log.setAction(entry[0]);
            log.setEntityType(entry[1]);
            log.setActorEmail(entry[2]);
            log.setOutcome(entry[3]);
            log.setDetails(entry[0] + " recorded during demo seeding");
            log.setRequestMethod("POST");
            log.setRequestPath("/api/demo");
            log.setIpAddress("127.0.0.1");
            log.setCreatedAt(Instant.now().minus(minutes, ChronoUnit.MINUTES));
            minutes += 17;
            auditRepository.save(log);
        }
    }

    private String json(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to serialize seed data", ex);
        }
    }
}
