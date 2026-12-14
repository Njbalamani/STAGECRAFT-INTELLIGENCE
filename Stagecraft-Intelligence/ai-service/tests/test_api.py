from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health_and_models():
    health = client.get("/health")
    assert health.status_code == 200
    assert health.json()["status"] == "ok"

    models = client.get("/api/models")
    assert models.status_code == 200
    assert len(models.json()["models"]) >= 5


def test_forecast_is_advisory_and_bounded():
    response = client.post(
        "/api/forecast",
        json={
            "production_type": "ARENA",
            "audience_size": 18500,
            "duration_hours": 3.0,
            "scene_count": 12,
            "venue_capacity": 20000,
            "equipment_units": 40,
            "crew_size": 18,
            "complexity": "high",
        },
    )
    assert response.status_code == 200
    body = response.json()
    assert 1.5 <= body["predicted_setup_hours"] <= 72
    assert body["predicted_crew_required"] > 0
    assert 0.5 <= body["confidence"] <= 0.97


def test_conflict_detection_finds_overlap():
    response = client.post(
        "/api/conflicts",
        json={
            "items": [
                {"id": "a", "label": "Rehearsal A", "start": "2026-06-01T10:00:00Z", "end": "2026-06-01T12:00:00Z", "resource": "stage"},
                {"id": "b", "label": "Load-in B", "start": "2026-06-01T11:30:00Z", "end": "2026-06-01T13:00:00Z", "resource": "stage"},
                {"id": "c", "label": "Crew C", "start": "2026-06-01T15:00:00Z", "end": "2026-06-01T16:00:00Z", "resource": "crew"},
            ]
        },
    )
    assert response.status_code == 200
    body = response.json()
    assert body["has_conflicts"] is True
    assert body["conflict_count"] == 1
    assert body["conflicts"][0]["resource"] == "stage"


def test_cost_and_maintenance_outputs():
    cost = client.post(
        "/api/cost",
        json={"audience_size": 12000, "scene_count": 9, "equipment_units": 32, "crew_size": 14, "venue_tier": 3, "complexity": "medium"},
    )
    assert cost.status_code == 200
    body = cost.json()
    assert body["estimated_total"] > 0
    assert set(body["breakdown"]) == {"equipment", "crew", "vendor", "contingency"}

    risk = client.post(
        "/api/maintenance-risk",
        json={"asset_age_years": 9, "hours_used": 16000, "failures": 3, "last_service_days": 250, "category": "RIGGING", "condition": "POOR", "maintenance_records": 5},
    )
    assert risk.status_code == 200
    assert risk.json()["risk_level"] in {"HIGH", "CRITICAL"}


def test_summarize_returns_key_points():
    text = (
        "The production loads in on Monday at 08:00. Rigging inspection is required before any truss movement. "
        "Lighting cues remain unapproved and must be validated by the technical director. "
        "The budget is currently in review with finance. Safety briefing happens before every rehearsal call."
    )
    response = client.post("/api/summarize", json={"text": text, "max_sentences": 3})
    assert response.status_code == 200
    body = response.json()
    assert body["sentences"] == 5
    assert 1 <= len(body["key_points"]) <= 3
    assert 0 < body["compression_ratio"] <= 1
