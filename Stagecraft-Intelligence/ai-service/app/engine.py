from __future__ import annotations

import math
import re
from datetime import datetime, timezone
from typing import Any

import numpy as np
from sklearn.linear_model import LinearRegression

from .schemas import (
    ConflictItem,
    CostRequest,
    ForecastRequest,
    MaintenanceRiskRequest,
    SummarizeRequest,
)

COMPLEXITY = {"low": 0.0, "medium": 1.0, "high": 2.0}


def _clamp(value: float, low: float, high: float) -> float:
    return max(low, min(high, value))


def _training_matrix(rows: int, seed: int) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    rng = np.random.RandomState(seed)
    audience = rng.randint(800, 22000, rows)
    duration = rng.uniform(0.8, 6.0, rows)
    scenes = rng.randint(3, 24, rows)
    equipment = rng.randint(8, 90, rows)
    crew = rng.randint(4, 42, rows)
    complexity = rng.randint(0, 3, rows)
    venue_tier = rng.randint(1, 4, rows)
    matrix = np.column_stack(
        [audience, duration, scenes, equipment, crew, complexity, venue_tier]
    ).astype(float)
    return matrix, audience, scenes


def _train_setup_model() -> tuple[LinearRegression, float]:
    matrix, audience, scenes = _training_matrix(600, 42)
    target = (
        2.4
        + scenes * 0.42
        + audience / 4200.0
        + matrix[:, 3] * 0.035
        + matrix[:, 5] * 0.9
        + (matrix[:, 1] - 2.0) * 0.18
        + np.random.RandomState(7).normal(0, 0.35, matrix.shape[0])
    )
    model = LinearRegression().fit(matrix, target)
    return model, float(model.score(matrix, target))


def _train_cost_model() -> tuple[LinearRegression, float]:
    matrix, audience, scenes = _training_matrix(600, 99)
    target = (
        38000.0
        + audience * 3.1
        + scenes * 4200.0
        + matrix[:, 1] * 9500.0
        + matrix[:, 3] * 780.0
        + matrix[:, 4] * 1650.0
        + matrix[:, 5] * 14000.0
        + matrix[:, 6] * 12000.0
        + np.random.RandomState(11).normal(0, 6500, matrix.shape[0])
    )
    model = LinearRegression().fit(matrix, target)
    return model, float(model.score(matrix, target))


SETUP_MODEL, SETUP_R2 = _train_setup_model()
COST_MODEL, COST_R2 = _train_cost_model()


def forecast(request: ForecastRequest) -> dict[str, Any]:
    complexity = COMPLEXITY.get(request.complexity, 1.0)
    features = np.array(
        [[
            request.audience_size,
            request.duration_hours,
            request.scene_count,
            request.equipment_units,
            request.crew_size,
            complexity,
            3 if request.venue_capacity > 12000 else 2,
        ]]
    )
    setup = float(SETUP_MODEL.predict(features)[0])
    setup = round(_clamp(setup, 1.5, 72.0), 1)
    crew_required = int(
        _clamp(
            3
            + request.scene_count * 0.55
            + request.equipment_units * 0.16
            + complexity * 2.0,
            4,
            90,
        )
    )
    equipment_required = int(
        _clamp(request.equipment_units + request.scene_count * 1.4, 4, 260)
    )
    buffer_hours = round(_clamp(setup * 0.14 + complexity * 0.5, 0.5, 12.0), 1)
    penalty = 0.0
    risk_factors: list[str] = []
    if request.scene_count > 14:
        penalty += 0.08
        risk_factors.append("High scene count increases changeover complexity.")
    if request.audience_size > 15000:
        penalty += 0.05
        risk_factors.append("Large audience requires expanded front-of-house and egress staffing.")
    if request.crew_size < crew_required:
        penalty += 0.06
        risk_factors.append("Assigned crew is below the projected requirement.")
    if request.duration_hours > 4.5:
        penalty += 0.04
        risk_factors.append("Long runtime increases fatigue and turnaround risk.")
    if not risk_factors:
        risk_factors.append("No elevated scheduling risk factors detected.")
    confidence = round(_clamp(0.63 + 0.3 * SETUP_R2 - penalty, 0.55, 0.97), 2)
    return {
        "predicted_setup_hours": setup,
        "predicted_crew_required": crew_required,
        "predicted_equipment_units": equipment_required,
        "schedule_buffer_hours": buffer_hours,
        "confidence": confidence,
        "risk_factors": risk_factors,
        "method": "sklearn-linear-regression-v1",
    }


def _parse_instant(value: str) -> datetime:
    parsed = datetime.fromisoformat(value.replace("Z", "+00:00"))
    if parsed.tzinfo is None:
        parsed = parsed.replace(tzinfo=timezone.utc)
    return parsed.astimezone(timezone.utc)


def conflicts(items: list[ConflictItem]) -> dict[str, Any]:
    grouped: dict[str, list[dict[str, Any]]] = {}
    for item in items:
        try:
            start = _parse_instant(item.start)
            end = _parse_instant(item.end)
        except ValueError:
            continue
        if end <= start:
            continue
        grouped.setdefault(item.resource, []).append(
            {
                "id": item.id,
                "label": item.label,
                "start": start,
                "end": end,
                "startText": start.isoformat(),
                "endText": end.isoformat(),
            }
        )

    found: list[dict[str, Any]] = []
    for resource, entries in grouped.items():
        entries.sort(key=lambda e: e["start"])
        for index in range(len(entries) - 1):
            left = entries[index]
            right = entries[index + 1]
            if right["start"] < left["end"]:
                overlap = int((min(left["end"], right["end"]) - right["start"]).total_seconds())
                ratio = overlap / max(1, int((left["end"] - left["start"]).total_seconds()))
                found.append(
                    {
                        "resource": resource,
                        "severity": "HIGH" if ratio > 0.5 else "MEDIUM" if ratio > 0.2 else "LOW",
                        "overlap_seconds": overlap,
                        "left": {"id": left["id"], "label": left["label"], "start": left["startText"], "end": left["endText"]},
                        "right": {"id": right["id"], "label": right["label"], "start": right["startText"], "end": right["endText"]},
                        "recommendation": f"Reschedule or reassign '{right['label']}' to avoid {resource} overlap.",
                    }
                )
    found.sort(key=lambda c: c["overlap_seconds"], reverse=True)
    return {
        "has_conflicts": bool(found),
        "conflict_count": len(found),
        "conflicts": found,
        "method": "interval-overlap-analysis-v1",
    }


def cost(request: CostRequest) -> dict[str, Any]:
    complexity = COMPLEXITY.get(request.complexity, 1.0)
    features = np.array(
        [[
            request.audience_size,
            request.duration_hours,
            request.scene_count,
            request.equipment_units,
            request.crew_size,
            complexity,
            request.venue_tier,
        ]]
    )
    total = float(COST_MODEL.predict(features)[0])
    total = _clamp(total, 12000.0, 8_000_000.0)
    contingency_rate = 0.08 + complexity * 0.02
    equipment = total * 0.42
    crew = total * 0.27
    vendor = total * 0.21
    contingency = total * contingency_rate
    total = equipment + crew + vendor + contingency
    confidence = round(_clamp(0.6 + 0.32 * COST_R2, 0.55, 0.95), 2)
    return {
        "estimated_total": round(total, 2),
        "currency": "USD",
        "breakdown": {
            "equipment": round(equipment, 2),
            "crew": round(crew, 2),
            "vendor": round(vendor, 2),
            "contingency": round(contingency, 2),
        },
        "confidence": confidence,
        "method": "sklearn-linear-regression-v1",
    }


def maintenance_risk(request: MaintenanceRiskRequest) -> dict[str, Any]:
    condition_penalty = {
        "EXCELLENT": 0.0,
        "GOOD": 0.05,
        "FAIR": 0.15,
        "POOR": 0.28,
        "RETIRED": 0.4,
    }.get(request.condition.upper(), 0.12)
    category_penalty = {
        "LIGHTING": 0.05,
        "SOUND": 0.04,
        "VIDEO": 0.06,
        "RIGGING": 0.12,
        "POWER": 0.1,
        "STAGING": 0.08,
    }.get(request.category.upper(), 0.06)

    score = (
        0.3 * _clamp(request.asset_age_years / 12.0, 0.0, 1.0)
        + 0.24 * _clamp(request.hours_used / 20000.0, 0.0, 1.0)
        + 0.2 * _clamp(request.failures / 5.0, 0.0, 1.0)
        + 0.16 * _clamp(request.last_service_days / 365.0, 0.0, 1.0)
        + condition_penalty
        + category_penalty
    )
    score = round(_clamp(score, 0.0, 1.0), 3)
    probability = round(1.0 / (1.0 + math.exp(-6.0 * (score - 0.5))), 3)
    if score >= 0.75:
        level = "CRITICAL"
        action = "Remove from service and schedule immediate inspection."
    elif score >= 0.55:
        level = "HIGH"
        action = "Schedule preventive maintenance within 7 days."
    elif score >= 0.35:
        level = "MEDIUM"
        action = "Plan maintenance at next production break."
    else:
        level = "LOW"
        action = "Continue routine monitoring."

    factors: list[str] = []
    if request.asset_age_years > 7:
        factors.append("Asset age exceeds 7 years.")
    if request.hours_used > 12000:
        factors.append("High accumulated operating hours.")
    if request.failures >= 2:
        factors.append(f"{request.failures} prior repair events recorded.")
    if request.last_service_days > 180:
        factors.append("Last service is older than 180 days.")
    if request.condition.upper() in {"FAIR", "POOR", "RETIRED"}:
        factors.append(f"Condition reported as {request.condition.upper()}.")
    if not factors:
        factors.append("No elevated maintenance risk factors detected.")

    return {
        "risk_score": score,
        "risk_level": level,
        "failure_probability": probability,
        "recommended_action": action,
        "contributing_factors": factors,
        "confidence": round(_clamp(0.6 + 0.3 * min(request.maintenance_records, 6) / 6.0, 0.6, 0.95), 2),
        "method": "weighted-risk-model-v1",
    }


_STOPWORDS = {
    "the", "and", "for", "with", "that", "this", "from", "are", "was", "were",
    "has", "have", "will", "into", "over", "under", "than", "then", "their",
    "there", "they", "them", "its", "not", "but", "all", "any", "can", "may",
    "per", "via", "our", "your", "you", "who", "how", "what", "when", "where",
}


def summarize(request: SummarizeRequest) -> dict[str, Any]:
    text = request.text.strip()
    raw_sentences = [s.strip() for s in re.split(r"(?<=[.!?])\s+|\n+", text) if s.strip()]
    if not raw_sentences:
        raw_sentences = [text]
    words = re.findall(r"[A-Za-z0-9][A-Za-z0-9\-']+", text.lower())
    frequencies: dict[str, int] = {}
    for word in words:
        if len(word) < 4 or word in _STOPWORDS:
            continue
        frequencies[word] = frequencies.get(word, 0) + 1
    peak = max(frequencies.values(), default=1)

    scored: list[tuple[float, int, str]] = []
    for index, sentence in enumerate(raw_sentences):
        tokens = re.findall(r"[A-Za-z0-9][A-Za-z0-9\-']+", sentence.lower())
        lexical = sum(frequencies.get(token, 0) / peak for token in tokens if token in frequencies)
        lexical = lexical / max(1, len(tokens))
        position_bonus = 0.25 if index == 0 else 0.12 if index == 1 else 0.0
        length_penalty = 0.15 if len(tokens) < 4 else 0.0
        scored.append((lexical + position_bonus - length_penalty, index, sentence))

    chosen = sorted(sorted(scored, reverse=True)[: request.max_sentences], key=lambda item: item[1])
    summary = " ".join(item[2] for item in chosen)
    key_points = [item[2] for item in chosen[:5]]
    ratio = round(len(summary) / max(1, len(text)), 3)
    return {
        "summary": summary,
        "key_points": key_points,
        "sentences": len(raw_sentences),
        "compression_ratio": ratio,
        "method": "frequency-extractive-v1",
    }
