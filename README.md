<div align="center">

<img src="Stagecraft-Intelligence/assets/branding/stagecraft-hero.png" alt="STAGECRAFT INTELLIGENCE — cinematic hero banner showing a futuristic AI-powered stage production arena" width="100%" />

<br />
<br />

<img src="Stagecraft-Intelligence/assets/branding/stagecraft-logo.svg" alt="Stagecraft Intelligence logo" width="420" />

# STAGECRAFT INTELLIGENCE

### THE INTELLIGENCE BEHIND EVERY GREAT SHOW

**AI-Powered Stage Production & Live Entertainment Platform**

<p>
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-7c3aed?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img alt="Spring Boot 3" src="https://img.shields.io/badge/Spring_Boot-3.3-22d3ee?style=for-the-badge&logo=springboot&logoColor=0b0b10" />
  <img alt="React 18" src="https://img.shields.io/badge/React-18-ff4db8?style=for-the-badge&logo=react&logoColor=0b0b10" />
  <img alt="FastAPI" src="https://img.shields.io/badge/FastAPI-AI_Service-8b5cf6?style=for-the-badge&logo=fastapi&logoColor=white" />
  <img alt="Three.js" src="https://img.shields.io/badge/Three.js-3D_Stage-f5b041?style=for-the-badge&logo=threedotjs&logoColor=0b0b10" />
  <img alt="License MIT" src="https://img.shields.io/badge/License-MIT-e5e7eb?style=for-the-badge" />
</p>

<p>
  <a href="#-platform"><b>Platform</b></a> •
  <a href="#-visual-showcase"><b>Showcase</b></a> •
  <a href="#-feature-experience"><b>Features</b></a> •
  <a href="#-architecture"><b>Architecture</b></a> •
  <a href="#-technology-stack"><b>Tech Stack</b></a> •
  <a href="#-application-preview"><b>Preview</b></a> •
  <a href="#-quick-start"><b>Quick Start</b></a> •
  <a href="#-documentation"><b>Docs</b></a> •
  <a href="Stagecraft-Intelligence/README.md"><b>Technical README →</b></a>
</p>

<br />

<i>Plan. Design. Simulate. Rehearse. Command every show with intelligence.</i>

</div>

<br />

<div align="center">
  <img src="Stagecraft-Intelligence/assets/branding/stagecraft-motion.gif" alt="Animated cinematic stage lighting motion preview" width="100%" />
  <br />
  <sub><b>Live-motion visual identity</b> — cinematic lighting, holographic control energy, and a premium stage-command atmosphere (original generated asset).</sub>
</div>

<br />

---

## 🎬 Platform

**STAGECRAFT INTELLIGENCE** is a premium, full-stack platform for modern stage and live-entertainment operations. It brings production planning, 3D stage layout design, lighting simulation, crew/equipment coordination, rehearsals, safety workflows, budgets, media, audit, and explainable AI decision support into one cinematic command center.

Built as a real working system (not a concept mockup): a **Spring Boot + PostgreSQL/H2** backend, a **FastAPI AI engine**, and a **React/TypeScript + Three.js** frontend — organized inside [Stagecraft-Intelligence/](Stagecraft-Intelligence/).

> **Simulation & advisory notice (real capability boundary):** lighting previews are visual simulations (not validated photometric calculations). 3D stage/venue views are layout visualizations (not certified safety/rigging simulations). AI outputs are advisory decision support, not certified engineering/safety assessments.

<br />

## ✨ Visual Showcase

<div align="center">
<table>
  <tr>
    <td align="center" width="50%">
      <img src="Stagecraft-Intelligence/assets/illustrations/stage-production.png" alt="Stage production command visual" width="100%" /><br />
      <b>Stage Production Command</b><br />
      <sub>Scenes, cues, rehearsals, and live-show control flow.</sub>
    </td>
    <td align="center" width="50%">
      <img src="Stagecraft-Intelligence/assets/illustrations/intelligent-lighting.png" alt="Intelligent lighting simulation visual" width="100%" /><br />
      <b>Intelligent Lighting Simulation</b><br />
      <sub>Presets, cue stacks, DMX-modeled fixtures, visual preview.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="Stagecraft-Intelligence/assets/illustrations/futuristic-control-room.png" alt="Futuristic production control room visual" width="100%" /><br />
      <b>Futuristic Control Room</b><br />
      <sub>Operational visibility across production, risk, and performance.</sub>
    </td>
    <td align="center" width="50%">
      <img src="Stagecraft-Intelligence/assets/illustrations/entertainment-arena.png" alt="Futuristic entertainment arena visual" width="100%" /><br />
      <b>Entertainment Arena Vision</b><br />
      <sub>Large-scale venue planning for world-class live experiences.</sub>
    </td>
  </tr>
</table>
</div>

<br />

## 🚀 Feature Experience

| | Capability | What’s real in this build |
|---|---|---|
| 🎭 | **Stage Production Management** | Productions with lifecycle states, timelines/scenes, rehearsals, approvals, and production dashboards. |
| 🗓️ | **Event & Show Planning** | Venue/stage inventory, rehearsal scheduling, show metadata, upcoming activity and operational visibility. |
| 👥 | **Crew Coordination** | Crew profiles, role/availability management, assignments, and conflict-aware scheduling support. |
| 🎛️ | **Equipment & Asset Operations** | Equipment inventory, allocations, maintenance records, and explainable maintenance-risk scoring. |
| 💡 | **Lighting Simulation** | Fixture/preset/cue management with a Three.js visual beam preview (simulation, not photometric certification). |
| 🧊 | **3D Stage Designer** | Interactive stage layout workspace (React Three Fiber) with scene-graph editing and layout revisions. |
| 🎬 | **Media Operations** | Tenant-scoped media upload/list/download/delete with metadata and local storage integration. |
| 🧠 | **AI Decision Support** | Explainable setup-time forecast, cost-risk, conflict detection, maintenance risk, and rehearsal summarization. |
| 📊 | **Analytics & Control** | Dashboard KPIs, budget/risk views, audit trail, role-aware access (JWT/RBAC), multi-tenant isolation. |

<br />

## 🏗️ Architecture

<div align="center">
  <img src="Stagecraft-Intelligence/assets/diagrams/system-architecture.png" alt="Stagecraft Intelligence system architecture diagram" width="100%" />
</div>

```mermaid
flowchart LR
    U[Production Team / Browser] --> FE[React + TypeScript + Vite\nThree.js 3D Stage & Lighting]
    FE -->|REST /api + JWT| BE[Spring Boot 3 API\nRBAC • Multi-tenancy • Audit]
    FE -->|STOMP /ws| BE
    BE --> DB[(PostgreSQL / H2 local)]
    BE --> FS[(Tenant Media Storage)]
    BE -->|RestClient + fallback| AI[FastAPI AI Engine\nForecast • Risk • Conflicts • Summary]
    AI --> ML[(sklearn models + rules)]
```

**How it flows:** the React frontend handles planning, 3D stage design, and lighting simulation; the Spring Boot backend enforces auth/tenancy and owns business workflows; the FastAPI service provides explainable AI advisory outputs; PostgreSQL/H2 and tenant storage persist operational data.

<br />

## 🧰 Technology Stack

<div align="center">

| Layer | Technologies (actual) |
|---|---|
| **Frontend** | React 18, TypeScript, Vite 5, React Router 6, Three.js / React Three Fiber / Drei, Zustand, Recharts, Lucide |
| **Backend** | Java 21, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA, Validation, Actuator, WebSocket/STOMP, Flyway, OpenAPI |
| **AI Engine** | Python, FastAPI, Pydantic v2, scikit-learn, numpy, pandas, uvicorn |
| **Data** | PostgreSQL (prod/compose), H2 (local/test), tenant-scoped file storage |
| **Infra / Delivery** | Dockerfiles, Docker Compose, Kubernetes manifest, Nginx SPA config |
| **Testing** | JUnit 5 / MockMvc integration tests, pytest, Vite production build |

</div>

<br />

## 🖥️ Application Preview

> Real screenshots captured from the locally running application (built frontend + Spring Boot backend + AI service, seeded demo data).

<div align="center">
<table>
  <tr>
    <td align="center" width="50%">
      <img src="Stagecraft-Intelligence/assets/screenshots/login-screen.png" alt="Stagecraft login screen" width="100%" /><br /><b>Secure Login</b>
    </td>
    <td align="center" width="50%">
      <img src="Stagecraft-Intelligence/assets/screenshots/dashboard.png" alt="Stagecraft operations dashboard" width="100%" /><br /><b>Operations Dashboard</b>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="Stagecraft-Intelligence/assets/screenshots/production-management.png" alt="Production management screen" width="100%" /><br /><b>Production Management</b>
    </td>
    <td align="center" width="50%">
      <img src="Stagecraft-Intelligence/assets/screenshots/event-management.png" alt="Rehearsals and event planning screen" width="100%" /><br /><b>Rehearsals / Event Planning</b>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="Stagecraft-Intelligence/assets/screenshots/stage-designer.png" alt="3D stage designer screen" width="100%" /><br /><b>3D Stage Designer</b>
    </td>
    <td align="center" width="50%">
      <img src="Stagecraft-Intelligence/assets/screenshots/lighting-studio.png" alt="Lighting studio simulation screen" width="100%" /><br /><b>Lighting Studio (Simulation)</b>
    </td>
  </tr>
</table>

<img src="Stagecraft-Intelligence/assets/screenshots/analytics.png" alt="AI studio and analytics screen" width="100%" />
<br /><b>AI Studio / Analytics</b>
</div>

<br />

## ⚡ Quick Start

### Prerequisites
- Java 21 + Maven 3.9+
- Node.js 20+ + npm
- Python 3.11+

### Run locally

```powershell
# 1) Backend (Terminal 1)
cd Stagecraft-Intelligence/backend
mvn spring-boot:run
# API: http://localhost:8080  |  Swagger: /swagger-ui/index.html

# 2) AI Service (Terminal 2)
cd Stagecraft-Intelligence/ai-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000

# 3) Frontend (Terminal 3)
cd Stagecraft-Intelligence/frontend
npm install
npm run dev
# UI: http://localhost:5173
```

**Demo login (seeded):** dmin@stagecraft.io / Admin#2026 (tenant 
ebula-live)

> Windows PowerShell note: if 
pm.ps1 is blocked, use cmd /c npm install and cmd /c npm run dev. Full setup/troubleshooting: [Setup Guide](Stagecraft-Intelligence/docs/SETUP_GUIDE.md).

<br />

## 📚 Documentation

| Document | Description |
|---|---|
| [Technical README](Stagecraft-Intelligence/README.md) | Full in-project technical guide (run, config, structure, notes) |
| [Project Overview](Stagecraft-Intelligence/docs/PROJECT_OVERVIEW.md) | Vision, problem, solution, scope |
| [Architecture](Stagecraft-Intelligence/docs/ARCHITECTURE.md) | Components, tenancy, AI flow, security |
| [Features](Stagecraft-Intelligence/docs/FEATURES.md) | Implemented / partial / planned capability matrix |
| [Setup Guide](Stagecraft-Intelligence/docs/SETUP_GUIDE.md) | Local setup and common issues |
| [Deployment](Stagecraft-Intelligence/docs/DEPLOYMENT.md) | Docker / Kubernetes / production checklist |
| [AI Engine](Stagecraft-Intelligence/docs/AI_ENGINE.md) | Models, endpoints, advisory boundaries |
| [Testing](Stagecraft-Intelligence/docs/TESTING.md) | Test commands and verified results |
| [Verification](Stagecraft-Intelligence/docs/VERIFICATION.md) | Workspace verification log and evidence |
| [Screenshots](Stagecraft-Intelligence/docs/SCREENSHOTS.md) | Visual index and capture notes |
| [Roadmap](Stagecraft-Intelligence/docs/ROADMAP.md) | Next steps and future vision |
| [Changelog](Stagecraft-Intelligence/docs/CHANGELOG.md) | Release notes |

<br />

## 🗂️ Project Structure

```text
STAGECRAFT-INTELLIGENCE/
├── README.md                          # Cinematic landing README (this file)
├── LICENSE
├── .gitignore
└── Stagecraft-Intelligence/           # Main application
    ├── backend/                       # Spring Boot API (Java 21, Maven)
    ├── ai-service/                    # FastAPI AI engine (Python)
    ├── frontend/                      # React + TypeScript + Vite + Three.js
    ├── infra/                         # Docker Compose + Kubernetes manifests
    ├── scripts/                       # Local run helpers
    ├── docs/                          # Full documentation suite
    ├── assets/
    │   ├── branding/                  # Hero, motion GIF, logo, banners
    │   ├── illustrations/             # Cinematic feature visuals
    │   ├── screenshots/               # Real application screenshots
    │   └── diagrams/                  # Architecture/workflow diagrams
    ├── ai-engine/                     # Module map
    ├── stage-management/              # Module map
    ├── production-engine/             # Module map
    ├── event-management/              # Module map
    ├── lighting-control/              # Module map
    ├── audio-management/              # Module map
    ├── media-engine/                  # Module map
    ├── database/                      # Module map
    ├── integrations/                  # Module map
    ├── storage/                       # Local runtime storage (gitkept)
    ├── .env.example
    ├── LICENSE
    └── README.md                      # Technical README
```

<br />

## ✅ Testing & Verification

| Check | Command | Result (verified) |
|---|---|---|
| Backend integration tests | mvn test (in ackend/) | **PASS** — 4 tests, 0 failures |
| AI service tests | python -m pytest -q (in i-service/) | **PASS** — 5 passed |
| Frontend production build | 
pm run build (in rontend/) | **PASS** — Vite build succeeded |
| Local smoke (no Docker) | run backend + AI + built frontend | **PASS** — health/login/dashboard/seeded counts/AI forecast verified |

Details and evidence: [TESTING.md](Stagecraft-Intelligence/docs/TESTING.md) • [VERIFICATION.md](Stagecraft-Intelligence/docs/VERIFICATION.md)

<br />

## 🧭 Roadmap

| Implemented (real) | Next / Planned |
|---|---|
| Multi-tenant JWT/RBAC platform core | Browser E2E automation suite (Playwright/Cypress) |
| 3D stage designer + layout revisions | Real-time collaboration/presence hardening |
| Lighting simulation studio (visual) | Hardware adapters (DMX/Art-Net/sACN) — *not implemented* |
| AI forecast/conflict/risk/summarization | SSO/OIDC + managed cloud storage adapters |
| Docker/K8s deployment artifacts | Observability (OTel/metrics/SIEM) & production hardening |

<br />

## 👤 Author & License

<div align="center">

**N J Bala Manikantan**  
GitHub: [@Njbalamani](https://github.com/Njbalamani)  
License: [MIT](Stagecraft-Intelligence/LICENSE) — Copyright (c) 2026 N J Bala Manikantan

<br />

<img src="Stagecraft-Intelligence/assets/branding/stagecraft-banner-secondary.png" alt="Stagecraft Intelligence secondary banner" width="100%" />

<sub>STAGECRAFT INTELLIGENCE • cinematic operations for live production teams • built with craft, verified with evidence.</sub>

</div>

