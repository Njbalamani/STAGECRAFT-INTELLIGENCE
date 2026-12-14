# Screenshots & Visuals

## Real Captured Visual

### Login / Platform Entry (real screenshot)
![Login preview](../assets/screenshots/login-preview.png)

- Source: built frontend (`npm run build`) served locally and captured via headless Edge.
- This is a real UI render, not a hand-drawn mockup.

## Brand / Architecture Visuals
### Hero Banner
![Hero banner](../assets/branding/hero-banner.svg)

### Architecture (Mermaid)
```mermaid
flowchart LR
    FE[React + Three.js UI] -->|REST/JWT + WS| BE[Spring Boot API]
    BE --> DB[(PostgreSQL/H2)]
    BE --> ST[(Storage)]
    BE --> AI[FastAPI AI]
```

### 3D Stage & Lighting (described)
- Stage Designer: grid stage, truss/lighting fixtures, camera controls, asset placement and transform inspector, revisioned layout save.
- Lighting Studio: preset/cue selection and simulated beam cones/intensity color cues.

## System Architecture Diagram
![System architecture](../assets/diagrams/system-architecture.svg)

## Application Preview Captures
The following are real captures from a local run of the built frontend with the Spring Boot backend and AI service running and seeded demo data:

- `login-screen.png` — secure login screen
- `dashboard.png` — operations command center
- `production-management.png` — production management
- `event-management.png` — rehearsals/event planning
- `stage-designer.png` — 3D stage designer
- `lighting-studio.png` — lighting simulation studio
- `analytics.png` — AI Studio / analytics

## Notes on Additional Screenshots
No additional authenticated in-app screenshots are included because no automated browser login capture was recorded during this run. The commands/results are documented in [VERIFICATION.md](VERIFICATION.md). Do not treat missing screenshots as missing functionality.


