# Architecture

## High-Level Component Diagram
```mermaid
flowchart TB
    subgraph Client[Frontend (React + Vite + TS)]
      UI[Role-aware UI Pages]
      STAGE[3D Stage/Lighting Scene\nReact Three Fiber]
      STORE[Zustand Auth/State]
      API[Typed API Client]
    end

    subgraph Backend[Spring Boot 3 / Java 21]
      SEC[JWT Auth + RBAC]
      TENANT[Tenant Context + Hibernate Filter]
      CTRL[REST Controllers]
      SVC[Services]
      AUDIT[Audit AOP]
      WS[STOMP/WebSocket Broker]
      REPO[JPA Repositories]
      AIC[AiAssistantService\nRestClient + fallback]
    end

    subgraph Data[Data & Files]
      DB[(PostgreSQL / H2 local)]
      FS[(Tenant Storage Root)]
    end

    subgraph AI[FastAPI AI Service]
      ROUTES[API Routes]
      ENGINE[Forecast/Conflict/Risk/Summary Engine]
      MODEL[(sklearn models / rules)]
    end

    UI --> API
    STAGE --> UI
    STORE --> API
    API -->|/api/* JWT| CTRL
    API -->|/ws STOMP| WS
    CTRL --> SEC --> TENANT --> SVC
    SVC --> AUDIT
    SVC --> REPO --> DB
    SVC --> FS
    SVC --> AIC -->|HTTP| ROUTES --> ENGINE --> MODEL
    WS --> UI
```

## Backend Structure (actual)
- `config/` ? security, JWT filter, CORS, tenancy resolver/filter, OpenAPI, web socket.
- `controller/` ? REST endpoints per domain.
- `service/` ? business logic, AI proxy, storage, dashboard.
- `domain/entity` + `domain/enums` ? JPA model.
- `repository/` ? Spring Data JPA queries.
- `dto/` ? request/response records.
- `audit/` ? `@Audited` + aspect.
- `seed/` ? idempotent demo data seeder.
- `common/` ? tenant context, exceptions, API envelope.

## Multi-Tenancy
- Tenant-aware entities extend `TenantAwareEntity` (`@TenantId tenantId`).
- `TenantContext` holds current tenant per request.
- `TenantIdentifierResolver` + `JpaTenancyConfig` integrate Hibernate discriminator tenancy.
- Public endpoints (auth/health/docs) bypass tenant requirement; protected endpoints require tenant context.

## AI Integration Flow
```mermaid
sequenceDiagram
    participant UI as Frontend
    participant API as Spring Boot
    participant AI as FastAPI AI
    UI->>API: POST /api/ai/forecast/{productionId} (JWT)
    API->>API: Load production + tenant context
    API->>AI: POST /api/forecast
    alt AI available
      AI-->>API: forecast + explanation
      API-->>UI: 200 ApiResponse
    else AI unavailable
      API-->>UI: 503 graceful error (no crash)
    end
```

## 3D/Simulation Layer
- `frontend/src/three/StageScene.tsx` renders a Three.js/R3F scene (stage platform, grid, lights, beams, asset meshes).
- `StageDesignerPage` manages scene-graph state and saves layout revisions via backend.
- `LightingPage` provides cue controls and simulated beam/preset visualization.
- These are visual planning aids, not certified photometric/structural simulations.

## Security
- Stateless JWT, role-based method/route protection.
- Password hashing (Spring Security).
- CORS configured by property.
- Audit trail for key actions.
- Validation via Jakarta Validation.

## Storage
- Media stored under configurable local `storage/` root (tenant-scoped paths).
- Database stores metadata; file bytes stay on storage root.
