from __future__ import annotations

from typing import Any, Literal

from pydantic import BaseModel, Field


class SummarizeRequest(BaseModel):
    text: str = Field(min_length=1)
    max_sentences: int = Field(default=5, ge=1, le=20)


class SummarizeResponse(BaseModel):
    summary: str
    key_points: list[str]
    sentences: int
    compression_ratio: float
    method: str


class ForecastRequest(BaseModel):
    production_type: str = "ARENA"
    audience_size: int = Field(default=2500, ge=0)
    duration_hours: float = Field(default=2.0, gt=0)
    scene_count: int = Field(default=6, ge=0)
    venue_capacity: int = Field(default=2500, ge=0)
    equipment_units: int = Field(default=20, ge=0)
    crew_size: int = Field(default=8, ge=0)
    complexity: Literal["low", "medium", "high"] = "medium"


class ForecastResponse(BaseModel):
    predicted_setup_hours: float
    predicted_crew_required: int
    predicted_equipment_units: int
    schedule_buffer_hours: float
    confidence: float
    risk_factors: list[str]
    method: str


class ConflictItem(BaseModel):
    id: str | None = None
    label: str = "item"
    start: str
    end: str
    resource: str = "stage"


class ConflictRequest(BaseModel):
    items: list[ConflictItem] = Field(default_factory=list)


class ConflictResponse(BaseModel):
    has_conflicts: bool
    conflict_count: int
    conflicts: list[dict[str, Any]]
    method: str


class CostRequest(BaseModel):
    production_type: str = "ARENA"
    audience_size: int = Field(default=2500, ge=0)
    duration_hours: float = Field(default=2.0, gt=0)
    scene_count: int = Field(default=6, ge=0)
    equipment_units: int = Field(default=20, ge=0)
    crew_size: int = Field(default=8, ge=0)
    venue_tier: int = Field(default=2, ge=1, le=3)
    complexity: Literal["low", "medium", "high"] = "medium"


class CostResponse(BaseModel):
    estimated_total: float
    currency: str
    breakdown: dict[str, float]
    confidence: float
    method: str


class MaintenanceRiskRequest(BaseModel):
    asset_age_years: float = Field(default=3.0, ge=0)
    hours_used: float = Field(default=2400, ge=0)
    failures: int = Field(default=0, ge=0)
    last_service_days: float = Field(default=30, ge=0)
    category: str = "LIGHTING"
    condition: str = "GOOD"
    maintenance_records: int = Field(default=0, ge=0)


class MaintenanceRiskResponse(BaseModel):
    risk_score: float
    risk_level: Literal["LOW", "MEDIUM", "HIGH", "CRITICAL"]
    failure_probability: float
    recommended_action: str
    contributing_factors: list[str]
    confidence: float
    method: str
