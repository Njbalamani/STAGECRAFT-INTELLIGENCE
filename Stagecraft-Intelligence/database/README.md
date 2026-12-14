# Database

## Implemented
- PostgreSQL (prod/docker) with H2 PostgreSQL-compat mode for local/test.
- JPA entities in `backend/src/main/java/com/stagecraft/intelligence/domain/entity`.
- Hibernate discriminator multi-tenancy (`tenantId` on `TenantAwareEntity`).
- Seed data (`DataSeeder`) for demo tenants.

## Key entities
Tenant, User, Venue, Stage, StageLayout, StageAsset, LightingFixture/Preset/Cue, ShowProduction, ProductionTimeline/Scene, Rehearsal, CrewMember/Assignment, EquipmentAsset/MaintenanceRecord, Vendor, ProductionBudget, SafetyInspection/IncidentRecord/RiskEntry, ApprovalRequest, MediaAsset, AuditLog, AiRecommendation.
