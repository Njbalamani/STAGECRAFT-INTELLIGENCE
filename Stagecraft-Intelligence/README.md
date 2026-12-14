# STAGECRAFT INTELLIGENCE — Technical README

> Full-stack implementation for the STAGECRAFT INTELLIGENCE platform. This is the application root (backend + AI service + frontend + infra + docs).

## Contents
- [System Summary](#system-summary)
- [Actual Tech Stack](#actual-tech-stack)
- [Repository Layout](#repository-layout)
- [Backend](#backend)
- [AI Service](#ai-service)
- [Frontend](#frontend)
- [Configuration](#configuration)
- [Run Locally](#run-locally)
- [Testing & Verification](#testing--verification)
- [Deployment Artifacts](#deployment-artifacts)
- [Security / Safety Notes](#security--safety-notes)
- [Troubleshooting](#troubleshooting)

## System Summary
STAGECRAFT INTELLIGENCE provides a role-aware workspace for live production operations: venues/stages, 3D stage layout revisions, lighting presets/cues (simulation), productions/timelines/scenes, rehearsals, crew/equipment, vendors/budgets, safety/approvals, media, audit, and AI-assisted planning.

**Advisory/simulation notice:** lighting previews are visual simulations (not validated photometric calculations). 3D venue/stage views are layout visualizations (not certified safety simulations). AI outputs are advisory decision support.

## Actual Tech Stack

| Layer | Implementation (verified in source) |
|---|---|
| Backend | Java 21, Spring Boot 3.3.5, Spring Web/Security/Data JPA/Validation/Actuator/WebSocket, Flyway, PostgreSQL + H2 (local/test), JWT (jjwt), springdoc OpenAPI |
| AI | Python 3.11+, FastAPI, Pydantic v2, scikit-learn/numpy/pandas, uvicorn, pytest/httpx |
| Frontend | React 18, TypeScript, Vite 5, React Router 6, React Three Fiber + Drei + Three.js, Recharts, Zustand, Lucide icons |
| Infra | Dockerfiles (backend/ai/frontend), Docker Compose, Kubernetes manifest, Nginx SPA config |
| Testing | JUnit 5/MockMvc integration tests, pytest API tests, Vite production build |

## Repository Layout
```text
Stagecraft-Intelligence/
├── backend/                 # Spring Boot API (Maven)
├── ai-service/              # FastAPI AI service
├── frontend/                # React + Vite UI
├── infra/                   # docker-compose.yml, k8s manifest
├── scripts/                 # local run helper
├── docs/                    # project documentation
├── assets/                  # branding/diagrams/screenshots
├── ai-engine/               # module map (docs)
├── stage-management/        # module map (docs)
├── production-engine/       # module map (docs)
├── event-management/        # module map (docs)
├── lighting-control/        # module map (docs)
├── audio-management/        # module map (docs)
├── media-engine/            # module map (docs)
├── database/                # module map (docs)
├── integrations/            # module map (docs)
├── storage/                 # local tenant-scoped file storage (runtime)
├── .env.example
├── LICENSE
└── README.md
```

## Backend

### Key capabilities
- Stateless JWT auth + RBAC (`PLATFORM_ADMIN`, `PRODUCTION_MANAGER`, `LIGHTING_DESIGNER`, `CREW_MANAGER`, `SAFETY_OFFICER`, `FINANCE_MANAGER`).
- Hibernate discriminator multi-tenancy (`tenantId` on tenant-aware entities; tenant resolved from request/JWT context).
- Domain modules: auth/tenants/users, venues/stages/layout revisions, lighting fixtures/presets/cues, productions/timelines/scenes, rehearsals, crew/assignments, equipment/maintenance, vendors/budgets, safety inspections/incidents/risks, approvals, media, AI recommendations, audit, dashboard.
- Audit AOP for audited mutating actions.
- WebSocket/STOMP broker (`/ws`, topic `/topic/tenant/{tenantId}/events`).
- OpenAPI/Swagger UI and actuator health.
- Flyway schema migration + demo seeder (idempotent).

### Run
```powershell
cd backend
mvn spring-boot:run
```
Default dev config: H2 file DB (`./storage/stagecraft-dev`), seed enabled, port 8080.

### Build / test
```powershell
mvn clean test
mvn clean package
```

## AI Service

### Endpoints
- `GET /health`
- `GET /api/models`
- `POST /api/summarize`
- `POST /api/forecast`
- `POST /api/conflicts`
- `POST /api/cost`
- `POST /api/maintenance-risk`

### Run
```powershell
cd ai-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

### Test
```powershell
python -m pytest -q
```

## Frontend

### Key screens
Login, Dashboard, Productions, Stage Designer (3D), Venues/Stages, Lighting Studio (simulated), Crew, Equipment, Rehearsals, Budgets, Vendors, Safety, Approvals, AI Studio, Media, Audit, Settings.

### Run
```powershell
cd frontend
npm install
npm run dev
```
Vite proxies `/api` and `/ws` to `http://localhost:8080`.

### Build
```powershell
npm run build
```

## Configuration

See `.env.example` for reference values. Important backend properties (env-style / Spring):

| Property | Purpose |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Database connection (Postgres in prod/compose) |
| `JWT_SECRET` | JWT signing secret (change for real deployments) |
| `AI_SERVICE_URL` / `app.ai.base-url` | Backend -> AI service base URL |
| `STORAGE_ROOT` / `app.storage.root` | Tenant-scoped file storage root |
| `SEED_ENABLED` | Demo data seeding |
| `CORS_ORIGINS` | Allowed frontend origins |

## Run Locally
1. Start AI service on `:8000`.
2. Start backend on `:8080` (`mvn spring-boot:run`).
3. Start frontend on `:5173` (`npm run dev`).
4. Log in with a seeded demo account (see root README).

Windows helper: `scripts/run-local.ps1` (opens backend/AI/frontend processes).

## Testing & Verification

Verified in this workspace:
- Backend: `mvn test` — PASS (4 tests, 0 failures). Covers context load, seeded workspace, tenant isolation, AI-service-offline fallback.
- AI: `python -m pytest -q` — PASS (5 passed).
- Frontend: `npm run build` — PASS.
- Local smoke: backend (H2 file) + AI uvicorn; health/login/dashboard/seeded counts/AI forecast verified.

Not verified here: Docker daemon runtime, Kubernetes runtime, browser E2E automation, real hardware integrations.

Details: [`docs/VERIFICATION.md`](docs/VERIFICATION.md), [`docs/TESTING.md`](docs/TESTING.md).

## Deployment Artifacts
- `backend/Dockerfile` (multi-stage Maven build + JRE runtime)
- `ai-service/Dockerfile`
- `frontend/Dockerfile` + `frontend/nginx.conf`
- `infra/docker-compose.yml` (postgres, ai, backend, frontend)
- `infra/k8s/stagecraft.yaml`

See [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md).

## Safety / Simulation Notice
- Lighting previews are visual simulations, not validated photometric calculations.
- 3D venue/stage views are layout visualizations, not certified safety or rigging simulations.
- AI outputs are advisory decision support, not certified engineering/safety assessments.

## Security / Safety Notes
- Change `JWT_SECRET` and all credentials before any real deployment.
- Do not commit secrets; use env/secret managers.
- Multi-tenancy is enforced by application-level tenant context; validate for your threat model before production use.
- AI outputs and 3D/lighting previews are advisory/simulated only.

## Troubleshooting
- **Backend can't reach AI:** AI endpoints that proxy to AI return a graceful 503; start AI service or check `app.ai.base-url`.
- **Frontend npm on Windows PowerShell:** use `cmd /c npm ...` if script execution policy blocks `npm.ps1`.
- **H2 lock / local DB quirks:** use a file DB path with `;DB_CLOSE_DELAY=-1` for local process runs; keep only one process attached when using file H2.
- **Docker compose fails:** ensure Docker daemon is running; compose was not runtime-verified in this workspace.

