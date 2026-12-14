# Verification Log

## Environment (workspace)
- Windows (win32), D: workspace
- Java 21 (Temurin), Maven available
- Node v24.14.1 / npm 11.11.0 (`npm` invoked via `cmd /c` in PowerShell)
- Python 3.12.10
- Docker CLI present; **Docker daemon not running**

## Commands & Results

| Area | Command | Result |
|---|---|---|
| Backend tests | `mvn test` (backend) | PASS (4 tests, 0 failures, 0 errors) |
| AI tests | `python -m pytest -q` (ai-service) | PASS (5 passed) |
| Frontend build | `cmd /c npm run build` (frontend) | PASS (Vite build; dist generated) |
| Local smoke | run backend jar + uvicorn (local ports) | PASS (health/login/dashboard/counts/AI forecast) |

## Smoke Evidence (summary)
- Health: `GET /actuator/health` => `UP`
- Auth: `POST /api/auth/login` (admin@stagecraft.io) => JWT issued (`PLATFORM_ADMIN`, tenant `nebula-live`)
- Dashboard: `GET /api/dashboard` => `venues=2`, `productions=4`, `aiRecommendations=2`
- Seeded counts: venues 2 / productions 4 / stages 3 / fixtures 25 / presets 4 / cues 14 / crew 12 / assignments 10 / equipment 24 / maintenance 6 / vendors 5 / budgets 4 / inspections 5 / incidents 3 / risks 5 / approvals 4 / users 6
- AI: `POST /api/ai/forecast/{productionId}` => forecast response returned from AI service

## Visual Redesign Verification
- Outer README redesigned as a cinematic GitHub landing page.
- Hero image: `assets/branding/stagecraft-hero.png` (1600x720).
- Motion GIF: `assets/branding/stagecraft-motion.gif` (1600x720, optimized).
- All local image/link paths in the outer README verified to exist (49 references, 0 broken).
- Mermaid fences: 1 block; markdown code fences balanced (6).
- Local Markdown render preview generated and inspected for basic HTML/markup validity.

## Screenshots
- `assets/screenshots/login-preview.png` ? real headless capture of the built frontend login screen served locally (not a mockup).

## Known Gaps / Honest Limits
- Docker Compose / Kubernetes not runtime-verified.
- No real DMX/audio hardware integrations.
- 3D/lighting are simulations; AI is advisory.
- No browser E2E automation suite.

