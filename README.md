# STAGECRAFT INTELLIGENCE

<div align="center">

![Stagecraft Intelligence Banner](Stagecraft-Intelligence/assets/branding/hero-banner.svg)

### AI-Powered Stage Production & Live Entertainment Platform

Plan, design, simulate, rehearse, and manage live productions from one cinematic control platform.

[Explore the Platform](#platform-preview) • [Architecture](#architecture-at-a-glance) • [Quick Start](#quick-start) • [Documentation](#documentation) • [Verification](#verification)

</div>

---

## Overview

**STAGECRAFT INTELLIGENCE** is a full-stack platform for modern stage and live-event operations. It combines production planning, stage/venue management, crew and equipment workflows, budget/risk controls, media operations, and an explainable AI decision-support layer in one role-aware workspace.

This repository is organized as a **landing repo**: the full application lives in [Stagecraft-Intelligence/](Stagecraft-Intelligence/).

> **Simulation & safety notice:** lighting previews are visual simulations (not validated photometric calculations). Venue/stage 3D views are layout visualizations (not certified safety simulations). AI outputs are advisory decision support (not certified engineering/safety assessments).

## Platform Preview

<div align="center">

![Stagecraft login preview](Stagecraft-Intelligence/assets/screenshots/login-preview.png)

*Real screenshot captured from a local headless render of the built frontend login screen (Vite build served locally).*

</div>

## What Makes It Different

- **3D stage designer** — React Three Fiber scene graph for venue/stage layout visualization and revisioned stage layouts.
- **Lighting studio (simulation)** — fixture/preset/cue workflow with visual beam preview and explicit simulation notice.
- **AI operations copilot** — explainable setup-time forecasting, cost-risk scoring, conflict detection, maintenance-risk scoring, and rehearsal summarization.
- **Production control center** — productions, timelines, scenes/cues, rehearsals, approvals, budgets, vendors, crew, equipment, safety, media, audit.
- **Enterprise-ready backend** — Spring Boot 3 / Java 21, JWT RBAC, Hibernate discriminator multi-tenancy, Flyway schema, audit logging, OpenAPI, actuator health.
- **Deployment-ready packaging** — Dockerfiles, Docker Compose, Kubernetes manifest, local run script.

## Architecture at a Glance

`mermaid
flowchart LR
    U[Production Team / Browser] --> FE[React + TypeScript + Vite\nThree.js Stage/Lighting UI]
    FE -->|REST /api + JWT| BE[Spring Boot 3 API\nRBAC + Multi-tenancy + Audit]
    FE -->|STOMP /ws| BE
    BE --> PG[(PostgreSQL / H2 local)]
    BE --> ST[(Tenant Storage)]
    BE -->|RestClient| AI[FastAPI AI Service\nExplainable Forecast/Risk/Conflicts]
    AI --> M[(Trained sklearn models\n+ rule engines)]
`

More detail: [Architecture](Stagecraft-Intelligence/docs/ARCHITECTURE.md) • [inner technical README](Stagecraft-Intelligence/README.md).

## Module Map

| Area | Path | What it contains |
|---|---|---|
| Frontend app | [Stagecraft-Intelligence/frontend/](Stagecraft-Intelligence/frontend/) | React/TS/Vite UI, 3D stage scene, pages, API client |
| Backend API | [Stagecraft-Intelligence/backend/](Stagecraft-Intelligence/backend/) | Spring Boot API, security, tenancy, domain, seed, tests |
| AI service | [Stagecraft-Intelligence/ai-service/](Stagecraft-Intelligence/ai-service/) | FastAPI forecasting/conflict/risk/summarization |
| Docs | [Stagecraft-Intelligence/docs/](Stagecraft-Intelligence/docs/) | Architecture, setup, deployment, testing, roadmap |
| Infra | [Stagecraft-Intelligence/infra/](Stagecraft-Intelligence/infra/) | Docker Compose + Kubernetes manifest |
| Scripts | [Stagecraft-Intelligence/scripts/](Stagecraft-Intelligence/scripts/) | Local run helper |
| Domain docs | Stagecraft-Intelligence/ai-engine/, stage-management/, production-engine/, etc. | Module-level mapping to implemented code |

## Quick Start

### Prerequisites
- Java 21, Maven 3.9+
- Node.js 20+ / npm
- Python 3.11+
- Docker (optional, for compose)

### 1) Backend
`powershell
cd Stagecraft-Intelligence/backend
mvn spring-boot:run
`
Backend: http://localhost:8080 (Swagger: /swagger-ui/index.html)

### 2) AI service
`powershell
cd Stagecraft-Intelligence/ai-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
`

### 3) Frontend
`powershell
cd Stagecraft-Intelligence/frontend
npm install
npm run dev
`
Frontend: http://localhost:5173

### Docker Compose
`powershell
cd Stagecraft-Intelligence/infra
docker compose up --build
`
*Not runtime-verified in this workspace because Docker daemon was unavailable; manifests/files are included.*

## Demo Credentials (seeded local/dev)

| Role | Email | Password | Tenant |
|---|---|---|---|
| Platform Admin | dmin@stagecraft.io | Admin#2026 | 
ebula-live |
| Producer | producer@stagecraft.io | Producer#2026 | 
ebula-live |
| Lighting | lighting@stagecraft.io | Lighting#2026 | 
ebula-live |
| Crew Manager | crew@stagecraft.io | Crew#2026 | 
ebula-live |
| Safety | safety@stagecraft.io | Safety#2026 | 
ebula-live |
| Finance | inance@stagecraft.io | Finance#2026 | 
ebula-live |

## Verification

Verified locally in this workspace:
- Backend tests: mvn test -> **PASS** (4 tests, 0 failures) — context load, seeded workspace, tenant isolation, AI 503 fallback.
- AI tests: python -m pytest -q -> **PASS** (5 passed).
- Frontend: 
pm run build -> **PASS** (Vite production build).
- Local smoke (no Docker): backend H2 + AI uvicorn; /actuator/health UP, admin login OK, dashboard counts OK, seeded endpoint counts OK, AI forecast endpoint returned payload.

See [VERIFICATION.md](Stagecraft-Intelligence/docs/VERIFICATION.md) and [TESTING.md](Stagecraft-Intelligence/docs/TESTING.md).

## Documentation

- [Technical README (inside app)](Stagecraft-Intelligence/README.md)
- [Project Overview](Stagecraft-Intelligence/docs/PROJECT_OVERVIEW.md)
- [Architecture](Stagecraft-Intelligence/docs/ARCHITECTURE.md)
- [Features](Stagecraft-Intelligence/docs/FEATURES.md)
- [Setup Guide](Stagecraft-Intelligence/docs/SETUP_GUIDE.md)
- [Deployment](Stagecraft-Intelligence/docs/DEPLOYMENT.md)
- [AI Engine](Stagecraft-Intelligence/docs/AI_ENGINE.md)
- [Testing](Stagecraft-Intelligence/docs/TESTING.md)
- [Screenshots / Visuals](Stagecraft-Intelligence/docs/SCREENSHOTS.md)
- [Roadmap](Stagecraft-Intelligence/docs/ROADMAP.md)
- [Changelog](Stagecraft-Intelligence/docs/CHANGELOG.md)

## Project Status

**MVP+ / demo-ready source release.** Core platform flows, AI advisory endpoints, tests, and packaging artifacts are implemented. Hardware control integrations (real DMX/console), production cloud deploy, and full browser E2E automation are not claimed as completed.

## Future Vision

- Real-time collaboration hardening (conflict-free stage edits, presence)
- Hardware integrations (DMX/Art-Net/sACN, audio consoles) behind adapters
- Managed object storage/CDN for media
- SSO/SAML/OIDC enterprise identity
- Observability stack (OpenTelemetry, metrics dashboards, SIEM export)
- Deeper simulation calibration workflows (explicitly validated where certified)

## Contributing / License / Author

- Contributions: open an issue/PR with a clear scope and verification notes.
- License: [MIT](Stagecraft-Intelligence/LICENSE) — Copyright (c) 2026 N J Bala Manikantan.
- Author: **N J Bala Manikantan** (GitHub: [Njbalamani](https://github.com/Njbalamani))

---
<div align="center"><sub>STAGECRAFT INTELLIGENCE • cinematic operations for live production teams • 2026</sub></div>
