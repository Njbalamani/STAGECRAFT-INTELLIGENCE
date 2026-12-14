# Features

Status legend: **Implemented** = present in code and/or verified; **Partial** = present but limited; **Planned** = not implemented.

## Platform / Foundation
| Feature | Status | Notes |
|---|---:|---|
| JWT authentication + RBAC | Implemented | Roles: PLATFORM_ADMIN, PRODUCTION_MANAGER, LIGHTING_DESIGNER, CREW_MANAGER, SAFETY_OFFICER, FINANCE_MANAGER |
| Multi-tenant data scoping | Implemented | Hibernate discriminator (`tenantId`) + tenant context resolver/filter |
| Demo seed data | Implemented | Two tenants, users, venues/stages, productions, cues, crew/equipment, etc. |
| Audit logging | Implemented | AOP-audited actions + audit API/UI |
| OpenAPI + health endpoints | Implemented | Swagger UI, actuator health |

## Stage & Visual Planning
| Feature | Status | Notes |
|---|---:|---|
| Venue/stage inventory | Implemented | CRUD/list endpoints and UI |
| 3D stage designer | Implemented | React Three Fiber scene, asset palette, transform inspector, revisions |
| Layout revisions/export payload | Implemented | Versioned layout records (`revision` field; API versioned) |
| Lighting fixtures/presets/cues | Implemented | CRUD + cue approval; DMX fields modeled |
| Lighting simulation preview | Implemented | Visual beam preview; explicitly *not* validated photometrics |

## Production Operations
| Feature | Status | Notes |
|---|---:|---|
| Productions + status lifecycle | Implemented | DRAFT/PLANNING/REHEARSAL/APPROVED/LIVE/COMPLETED/CANCELLED |
| Timelines/scenes/cues | Implemented | Timeline revisioning, scene analysis/reorder/lock/approve flows |
| Rehearsals & notes | Implemented | Scheduling and notes capture |
| Crew & assignments | Implemented | Crew profiles, availability/conflict-aware assignment support |
| Equipment & maintenance | Implemented | Inventory, allocation, maintenance records, risk scoring |
| Vendors & budgets | Implemented | Budget revisions/analysis, vendor records |
| Safety inspections/incidents/risks | Implemented | Records + severity/status workflows; advisory only |
| Approvals workflow | Implemented | Request/decision flow with audit |
| Media library | Implemented | Tenant-scoped upload/download/list/delete |
| Dashboard KPIs | Implemented | Aggregated operational metrics |

## AI Decision Support (Advisory)
| Feature | Status | Notes |
|---|---:|---|
| Setup-time forecast | Implemented | sklearn linear regressor + explanation payload |
| Cost risk forecast | Implemented | sklearn linear regressor + risk level |
| Conflict detection | Implemented | Rule-based crew-overlap / cue-collision checks |
| Maintenance risk scoring | Implemented | Weighted explainable scoring |
| Rehearsal summarization | Implemented | Extractive summarization |
| Graceful AI fallback | Implemented | Backend returns 503 when AI unavailable (tested) |

## Realtime / Integrations / Deployment
| Feature | Status | Notes |
|---|---:|---|
| WebSocket/STOMP events | Partial | Broker/topics configured; limited UI consumption |
| Docker/K8s manifests | Implemented | Files present; runtime not verified in this workspace |
| Real DMX/Art-Net/sACN control | Planned | Not implemented |
| Audio console/DSP integration | Planned | Not implemented |
| SSO/SAML/OIDC | Planned | Not implemented |
| Cloud object storage/CDN | Planned | Local storage adapter implemented |
