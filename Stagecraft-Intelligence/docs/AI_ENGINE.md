# AI Engine

## Purpose
Provide explainable, advisory decision support for live production planning and operations. The AI service does **not** perform certified photometric, structural, or safety engineering calculations.

## Service
- Location: `ai-service/`
- Framework: FastAPI + Pydantic v2
- Models/libs: scikit-learn (linear regression), numpy/pandas (data handling)

## Endpoints
| Endpoint | Function | Method |
|---|---|---|
| `/health` | service status | rule/model health |
| `/api/models` | model registry | metadata |
| `/api/summarize` | rehearsal/notes summarization | extractive |
| `/api/forecast` | setup-time prediction | linear regression |
| `/api/conflicts` | schedule/cue conflicts | rule-based |
| `/api/cost` | cost-risk prediction | linear regression |
| `/api/maintenance-risk` | equipment maintenance risk | weighted scoring |

## How it works
- **Forecasting:** deterministic synthetic-but-structured training samples produce stable explainable linear models at startup (no external ML artifacts required).
- **Conflict detection:** checks overlapping crew assignments and cue-time collisions; returns severity and human-readable reasons.
- **Maintenance risk:** weighted factors (condition, age, days since service, incidents) produce score/level/recommendation.
- **Summarization:** extractive sentence selection for rehearsal notes.

## Backend Integration
- Backend calls AI via `AiAssistantService` (`RestClient`, configurable `app.ai.base-url`).
- If AI is unavailable, backend returns a graceful 503 (covered by integration test).

## Safety / Limitations
- Advisory outputs only; human review required.
- Models are lightweight and trained on synthetic structured data for demo/MVP behavior.
- No autonomous control of lighting, audio, or safety systems.
