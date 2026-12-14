# Setup Guide

## Prerequisites
- Java 21 (Temurin recommended)
- Maven 3.9+
- Node.js 20+ and npm
- Python 3.11+
- (Optional) Docker Desktop / Compose

## 1. Clone
```bash
git clone https://github.com/Njbalamani/STAGECRAFT-INTELLIGENCE.git
cd STAGECRAFT-INTELLIGENCE/Stagecraft-Intelligence
```

## 2. Backend
```powershell
cd backend
mvn spring-boot:run
```
- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui/index.html
- Health: http://localhost:8080/actuator/health

Default local profile uses H2 file DB at `./storage/stagecraft-dev` and seeds demo data.

## 3. AI Service
```powershell
cd ai-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
```
- Health: http://localhost:8000/health

## 4. Frontend
```powershell
cd frontend
npm install
npm run dev
```
- UI: http://localhost:5173

> Windows PowerShell note: if `npm.ps1` is blocked, use `cmd /c npm install` / `cmd /c npm run dev`.

## 5. Login (demo seed)
Use `admin@stagecraft.io` / `Admin#2026` (tenant `nebula-live`) or other seeded users from the root README.

## Docker Compose (optional)
```powershell
cd infra
docker compose up --build
```
Runs Postgres + AI + backend + frontend. Requires a running Docker daemon.

## Common Issues
- **Port in use:** change server port / Vite port / AI port.
- **AI offline:** backend returns graceful 503 for AI-proxy endpoints; start AI service.
- **DB file lock (H2):** avoid multiple processes on same file DB.
- **CORS:** set `CORS_ORIGINS` for non-default frontend origins.
