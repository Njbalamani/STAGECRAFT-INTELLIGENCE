from __future__ import annotations

from datetime import datetime, timezone
from typing import Any

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from . import engine
from .schemas import (
    ConflictRequest,
    ConflictResponse,
    CostRequest,
    CostResponse,
    ForecastRequest,
    ForecastResponse,
    MaintenanceRiskRequest,
    MaintenanceRiskResponse,
    SummarizeRequest,
    SummarizeResponse,
)

SERVICE_VERSION = "1.0.0"
STARTED_AT = datetime.now(timezone.utc)

app = FastAPI(
    title="Stagecraft Intelligence AI Service",
    version=SERVICE_VERSION,
    description=(
        "Explainable forecasting, conflict detection, cost estimation, maintenance risk "
        "and summarization for live production teams. Outputs are advisory simulations, "
        "not certified engineering or safety determinations."
    ),
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/")
def root() -> dict[str, Any]:
    return {"service": "stagecraft-ai", "version": SERVICE_VERSION, "docs": "/docs"}


@app.get("/health")
def health() -> dict[str, Any]:
    return {
        "status": "ok",
        "service": "stagecraft-ai",
        "version": SERVICE_VERSION,
        "uptime_seconds": round((datetime.now(timezone.utc) - STARTED_AT).total_seconds(), 1),
        "models_loaded": 2,
    }


@app.get("/api/models")
def models() -> dict[str, Any]:
    return {
        "version": SERVICE_VERSION,
        "models": [
            {
                "name": "setup-duration-regressor",
                "kind": "LinearRegression",
                "r2": round(engine.SETUP_R2, 3),
                "purpose": "Predict load-in and setup duration.",
            },
            {
                "name": "cost-regressor",
                "kind": "LinearRegression",
                "r2": round(engine.COST_R2, 3),
                "purpose": "Estimate production cost envelope.",
            },
            {
                "name": "conflict-interval-analyzer",
                "kind": "Deterministic interval analysis",
                "purpose": "Detect schedule and resource overlaps.",
            },
            {
                "name": "maintenance-risk-model",
                "kind": "Weighted risk model",
                "purpose": "Score equipment maintenance risk.",
            },
            {
                "name": "extractive-summarizer",
                "kind": "Frequency extractive NLP",
                "purpose": "Summarize production briefs.",
            },
        ],
    }


@app.post("/api/summarize", response_model=SummarizeResponse)
def summarize(request: SummarizeRequest) -> dict[str, Any]:
    return engine.summarize(request)


@app.post("/api/forecast", response_model=ForecastResponse)
def forecast(request: ForecastRequest) -> dict[str, Any]:
    return engine.forecast(request)


@app.post("/api/conflicts", response_model=ConflictResponse)
def conflicts(request: ConflictRequest) -> dict[str, Any]:
    return engine.conflicts(request.items)


@app.post("/api/cost", response_model=CostResponse)
def cost(request: CostRequest) -> dict[str, Any]:
    return engine.cost(request)


@app.post("/api/maintenance-risk", response_model=MaintenanceRiskResponse)
def maintenance_risk(request: MaintenanceRiskRequest) -> dict[str, Any]:
    return engine.maintenance_risk(request)
