from app.anomaly_detector import anomaly_score
from app.central_intelligence import central_intelligence_score
from app.explanation_engine import decision, risk_level
from app.graph_risk_engine import graph_score
from app.identity_link_engine import identity_link_score
from app.rule_engine import rule_score
from app.schemas import FraudPredictionRequest, FraudPredictionResponse


def score_transaction(request: FraudPredictionRequest) -> FraudPredictionResponse:
    components = [
        ("bank_rules", *rule_score(request)),
        ("isolation_forest", *anomaly_score(request)),
        ("fraud_graph", *graph_score(request)),
        ("identity_links", *identity_link_score(request)),
        ("central_intelligence", *central_intelligence_score(request)),
    ]
    score = min(sum(component_score for _, component_score, _ in components), 1.0)
    reasons = [reason for _, _, component_reasons in components for reason in component_reasons]

    if not reasons:
        reasons = ["Transaction matches normal trusted behavior"]

    return FraudPredictionResponse(
        riskScore=round(score, 2),
        riskLevel=risk_level(score),
        decision=decision(score),
        reasons=reasons,
        components={name: round(component_score, 2) for name, component_score, _ in components},
    )
