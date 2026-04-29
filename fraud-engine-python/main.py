import os

from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse

from app.schemas import (
    FederatedUpdateRequest,
    FederatedUpdateResponse,
    FraudPredictionRequest,
    FraudPredictionResponse,
    HumoBotRequest,
    HumoBotResponse,
    SyntheticFraudResponse,
)
from app.risk_engine import score_transaction
from app.behavior_scam_detector import detect_scam
from app.central_intelligence import central_registry_snapshot, register_federated_update
from app.fraud_twin_engine import generate_synthetic_transactions

app = FastAPI(
    title="BharatShield Fraud Engine",
    description="Python AI fraud engine for BharatShield",
    version="1.0.0",
)

INTERNAL_API_KEY = os.getenv("FRAUD_ENGINE_API_KEY", "bharatshield-internal-dev-key")
PUBLIC_PATHS = {"/health", "/docs", "/openapi.json", "/redoc"}


@app.middleware("http")
async def require_internal_service_key(request: Request, call_next):
    if request.method == "OPTIONS" or request.url.path in PUBLIC_PATHS:
        return await call_next(request)
    if request.headers.get("X-Internal-Service-Key") != INTERNAL_API_KEY:
        return JSONResponse(
            status_code=401,
            content={"error": "UNAUTHORIZED", "message": "Missing or invalid X-Internal-Service-Key"},
        )
    return await call_next(request)


@app.get("/health")
def health():
    return {"status": "UP", "service": "bharatshield-fraud-engine"}


@app.post("/predict", response_model=FraudPredictionResponse)
def predict(request: FraudPredictionRequest):
    return score_transaction(request)


@app.post("/risk/evaluate", response_model=FraudPredictionResponse)
def risk_evaluate(request: FraudPredictionRequest):
    return score_transaction(request)


@app.post("/detect-scam", response_model=HumoBotResponse)
def scam_check(request: HumoBotRequest):
    return detect_scam(request)


@app.post("/humobot/analyze", response_model=HumoBotResponse)
def humobot_analyze(request: HumoBotRequest):
    return detect_scam(request)


@app.post("/generate-synthetic-fraud", response_model=SyntheticFraudResponse)
def synthetic(count: int = 20):
    return generate_synthetic_transactions(count)


@app.post("/retrain")
def retrain():
    return {
        "status": "ACCEPTED",
        "message": "Retraining hook ready. Connect analyst feedback export for production training.",
    }


@app.post("/federated/update", response_model=FederatedUpdateResponse)
def federated_update(request: FederatedUpdateRequest):
    propagated = register_federated_update(request)
    return FederatedUpdateResponse(
        status="ACCEPTED",
        aggregationRound=f"fl-{request.modelVersion}",
        message=f"Encrypted update from {request.bankId} queued and threat indicators propagated",
        propagatedEntities=propagated,
    )


@app.get("/central/registry")
def central_registry():
    return central_registry_snapshot()
