# Testing

## Automated Tests (verified)

### Backend (JUnit 5 / Spring Boot Test / MockMvc)
Command:
```powershell
cd Stagecraft-Intelligence/backend
mvn test
```
Result: **PASS** ? Tests run: 4, Failures: 0, Errors: 0.

Coverage:
- application context loads
- seeded admin workspace/dashboard access
- tenant isolation (cross-tenant access denied)
- AI endpoint returns graceful 503 when AI service is offline

### AI Service (pytest)
Command:
```powershell
cd Stagecraft-Intelligence/ai-service
python -m pytest -q
```
Result: **PASS** ? 5 passed.

Coverage:
- health endpoint
- forecast endpoint
- conflict detection
- maintenance risk
- summarization

### Frontend Build (TypeScript + Vite)
Command:
```powershell
cd Stagecraft-Intelligence/frontend
npm run build
```
Result: **PASS** ? production bundle generated.

## Smoke Verification (local, no Docker)
- Started AI service (uvicorn) on `127.0.0.1:8010`.
- Started backend jar on `127.0.0.1:8099` with H2 file DB (`DB_CLOSE_DELAY=-1`), seed enabled, Redis health disabled.
- Verified:
  - `/actuator/health` => UP
  - admin login => token issued for `PLATFORM_ADMIN` / `nebula-live`
  - dashboard => venues=2, productions=4, aiRecommendations=2
  - seeded counts => venues 2, productions 4, stages 3, fixtures 25, presets 4, cues 14, crew 12, assignments 10, equipment 24, maintenance 6, vendors 5, budgets 4, inspections 5, incidents 3, risks 5, approvals 4, users 6
  - `POST /api/ai/forecast/{productionId}` => forecast payload returned

## Not Run / Not Claimed
- Docker Compose / Kubernetes runtime verification (Docker daemon unavailable)
- Browser E2E (Playwright/Cypress) suite (not present)
- Load/performance/security penetration testing
- Hardware integration tests (no hardware integrations)
