# Changelog

## 2026-12-14 ? Repository organization & premium documentation
- Moved the full application into `Stagecraft-Intelligence/` to separate landing repo metadata from the product codebase.
- Added premium landing README and technical inner README.
- Added MIT license (`Copyright (c) 2026 N J Bala Manikantan`).
- Added structured docs set (overview, architecture, features, setup, deployment, AI engine, testing, verification, screenshots, roadmap, changelog).
- Added module mapping READMEs for domain areas.
- Added branded SVG hero banner and a real captured UI screenshot.
- Added `.env.example` and root `.gitignore` tuned for the reorganized layout.

## 2026-12-14 ? Core platform implementation (same codebase)
- Spring Boot backend (Java 21) with JWT/RBAC, multi-tenancy, domain APIs, audit, seeding, OpenAPI.
- FastAPI AI service with explainable forecast/conflict/cost/maintenance-risk/summarization endpoints.
- React/TypeScript/Vite frontend with 3D stage designer and lighting simulation studio.
- Docker/K8s/deployment artifacts and local run scripts.
- Automated tests: backend integration tests and AI pytest suite passing; frontend production build passing.
