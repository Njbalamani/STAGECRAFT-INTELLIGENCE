# AI Engine

This module maps to the implemented AI service in `../ai-service/`.

## Actual implementation
- FastAPI service (`ai-service/app/main.py`) exposing health/models/summarize/forecast/conflicts/cost/maintenance-risk endpoints.
- Explainable models in `ai-service/app/engine.py`:
  - Setup-time linear regressor (scikit-learn) trained on deterministic synthetic-but-structured samples.
  - Cost-risk linear regressor.
  - Rule-based conflict detection (overlapping crew shifts / cue collisions).
  - Weighted maintenance-risk scoring from condition/age/service history.
  - Extractive summarization for notes.
- Backend proxy/fallback: `backend/src/main/java/com/stagecraft/intelligence/service/AiAssistantService.java` (returns graceful 503 when AI is offline).

## Status
Implemented (advisory decision support). Not a certified photometric/structural/safety engine.
