package com.stagecraft.intelligence.domain.enums;

/**
 * Central enum taxonomy for the Stagecraft Intelligence domain.
 */
public final class DomainEnums {

    private DomainEnums() {
    }

    public enum Role {
        PLATFORM_ADMIN, PRODUCER, TECHNICAL_DIRECTOR, LIGHTING_DESIGNER, CREW, SAFETY_OFFICER, FINANCE, VIEWER
    }

    public enum StageStatus {
        ACTIVE, CONFIGURING, MAINTENANCE, OFFLINE
    }

    public enum AssetType {
        TRUSS, LED_WALL, SCREEN, RISER, PLATFORM, CUSTOM
    }

    public enum FixtureType {
        SPOT, WASH, BEAM, LASER, STROBE, LED_BAR, MOVING_HEAD
    }

    public enum ProductionStatus {
        DRAFT, PLANNING, REHEARSAL, APPROVED, LIVE, COMPLETED, CANCELLED
    }

    public enum TimelineStatus {
        DRAFT, IN_REVIEW, APPROVED, LOCKED
    }

    public enum SceneType {
        PERFORMANCE, TRANSITION, INTERMISSION, TECHNICAL, SOUNDCHECK
    }

    public enum RehearsalStatus {
        SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED
    }

    public enum CrewRole {
        STAGE_MANAGER, LIGHTING, SOUND, VIDEO, RIGGING, CAMERA, COSTUME, PRODUCTION_ASSISTANT, SAFETY, GENERAL
    }

    public enum AssignmentStatus {
        ASSIGNED, CONFIRMED, COMPLETED, ABSENT, CANCELLED
    }

    public enum EquipmentCategory {
        LIGHTING, SOUND, LED_DISPLAY, STAGE_STRUCTURE, VIDEO, CAMERA, CABLE, ACCESSORY
    }

    public enum EquipmentCondition {
        EXCELLENT, GOOD, FAIR, POOR, OUT_OF_SERVICE
    }

    public enum EquipmentStatus {
        AVAILABLE, ALLOCATED, IN_MAINTENANCE, RETIRED, RENTED_OUT, RENTED_IN
    }

    public enum MaintenanceType {
        PREVENTIVE, REPAIR, INSPECTION, CALIBRATION
    }

    public enum MaintenanceStatus {
        SCHEDULED, IN_PROGRESS, COMPLETED, OVERDUE
    }

    public enum VendorCategory {
        SOUND, LIGHTING, STAGING, VIDEO, LOGISTICS, SECURITY, CATERING, OTHER
    }

    public enum BudgetStatus {
        DRAFT, SUBMITTED, APPROVED, REVISED
    }

    public enum InspectionStatus {
        SCHEDULED, IN_PROGRESS, PASSED, FAILED, CONDITIONAL
    }

    public enum RiskLevel {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum IncidentSeverity {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum IncidentStatus {
        OPEN, INVESTIGATING, RESOLVED, CLOSED
    }

    public enum RiskStatus {
        OPEN, MITIGATED, ACCEPTED, CLOSED
    }

    public enum ApprovalType {
        TECHNICAL, BUDGET, SAFETY, PRODUCTION, AI_RECOMMENDATION
    }

    public enum ApprovalStatus {
        PENDING, APPROVED, REJECTED, CHANGES_REQUESTED
    }

    public enum MediaCategory {
        IMAGE, VIDEO, AUDIO, DOCUMENT, MODEL, OTHER
    }

    public enum AiRecommendationStatus {
        PENDING, APPROVED, REJECTED
    }

    public enum TenantStatus {
        ACTIVE, SUSPENDED, TRIAL
    }
}
