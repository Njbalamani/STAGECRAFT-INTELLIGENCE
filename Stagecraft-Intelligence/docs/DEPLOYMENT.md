# Deployment

## Deployment Artifacts (present)
- `backend/Dockerfile` ? Maven build + Temurin JRE runtime.
- `ai-service/Dockerfile` ? Python/FastAPI container.
- `frontend/Dockerfile` + `frontend/nginx.conf` ? Vite build served by Nginx.
- `infra/docker-compose.yml` ? Postgres + ai-service + backend + frontend.
- `infra/k8s/stagecraft.yaml` ? Kubernetes manifest.
- `scripts/run-local.ps1` ? local multi-process helper.

## Docker Compose
```powershell
cd Stagecraft-Intelligence/infra
docker compose up --build
```
Services/ports (default): frontend `:3000`, backend `:8080`, ai `:8000`, postgres `:5432`.

### Required env/secrets (real deploy)
- `DB_URL`, `DB_USER`, `DB_PASSWORD`
- `JWT_SECRET` (strong random value)
- `CORS_ORIGINS`
- `AI_SERVICE_URL` / `app.ai.base-url`
- storage path / persistent volume

## Kubernetes
`infra/k8s/stagecraft.yaml` provides a starting manifest. Before real use:
- externalize secrets (Secret manager / sealed secrets)
- set image registry/tags
- configure persistent volumes for Postgres and media storage
- add ingress/TLS, resource limits, probes, and network policies

## Runtime Verification Status
- **Docker Compose / K8s runtime:** NOT executed in this workspace (Docker daemon unavailable; no cluster). Manifests are included and lintable by inspection.
- **Local non-Docker run:** verified (backend + AI + frontend build/smoke).

## Production Checklist
- Replace demo secrets and seeded credentials.
- Use managed PostgreSQL and object storage.
- Enable TLS, secure cookies/headers, and log aggregation.
- Run vulnerability/dependency scans and backup/restore drills.
- Validate tenancy/RBAC with threat modeling and penetration testing.
