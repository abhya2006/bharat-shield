import hashlib

from app.schemas import FederatedUpdateRequest, FraudPredictionRequest


CENTRAL_BENEFICIARY_RISK: dict[str, float] = {}
CENTRAL_DEVICE_RISK: dict[str, float] = {}
CENTRAL_IP_PREFIX_RISK: dict[str, float] = {}
FEDERATED_EVENTS: list[dict] = []


def _risk_token(value: str, namespace: str) -> str:
    digest = hashlib.sha256(f"{namespace}:{value}".encode("utf-8")).hexdigest()
    return f"{namespace.upper()}-{digest[:10]}"


def register_federated_update(request: FederatedUpdateRequest) -> list[str]:
    propagated: list[str] = []

    for beneficiary in request.suspiciousBeneficiaries:
        CENTRAL_BENEFICIARY_RISK[beneficiary] = max(CENTRAL_BENEFICIARY_RISK.get(beneficiary, 0.0), 0.92)
        propagated.append(f"payee_risk_score:{_risk_token(beneficiary, 'payee')}:0.92")

    for device in request.suspiciousDevices:
        CENTRAL_DEVICE_RISK[device] = max(CENTRAL_DEVICE_RISK.get(device, 0.0), 0.72)
        propagated.append(f"device_risk_score:{_risk_token(device, 'device')}:0.72")

    for prefix in request.suspiciousIpPrefixes:
        CENTRAL_IP_PREFIX_RISK[prefix] = max(CENTRAL_IP_PREFIX_RISK.get(prefix, 0.0), 0.64)
        propagated.append(f"network_risk_score:{_risk_token(prefix, 'net')}:0.64")

    FEDERATED_EVENTS.insert(0, {
        "bankId": request.bankId,
        "modelVersion": request.modelVersion,
        "sampleCount": request.sampleCount or 0,
        "propagatedEntities": propagated,
        "privacyMode": "RISK_SCORE_ONLY",
    })
    del FEDERATED_EVENTS[10:]
    return propagated


def central_intelligence_score(request: FraudPredictionRequest) -> tuple[float, list[str]]:
    score = 0.0
    reasons: list[str] = []

    beneficiary_risk = CENTRAL_BENEFICIARY_RISK.get(request.beneficiaryId, 0.0)
    if beneficiary_risk >= 0.85:
        score += beneficiary_risk
        reasons.append("Central privacy-preserving payee risk score exceeds network block threshold")

    device_risk = CENTRAL_DEVICE_RISK.get(request.deviceId, 0.0)
    if device_risk:
        score += min(device_risk * 0.45, 0.35)
        reasons.append("Central privacy-preserving device risk score is elevated")

    if request.ipAddress:
        for prefix, prefix_risk in CENTRAL_IP_PREFIX_RISK.items():
            if request.ipAddress.startswith(prefix):
                score += min(prefix_risk * 0.45, 0.30)
                reasons.append("Central privacy-preserving network risk score is elevated")
                break

    return min(score, 0.95), reasons


def central_registry_snapshot() -> dict:
    return {
        "privacyMode": "RISK_SCORE_ONLY",
        "payeeRiskSignals": [
            {"token": _risk_token(beneficiary, "payee"), "riskScore": risk_score}
            for beneficiary, risk_score in sorted(CENTRAL_BENEFICIARY_RISK.items())
        ],
        "deviceRiskSignals": [
            {"token": _risk_token(device, "device"), "riskScore": risk_score}
            for device, risk_score in sorted(CENTRAL_DEVICE_RISK.items())
        ],
        "networkRiskSignals": [
            {"token": _risk_token(prefix, "net"), "riskScore": risk_score}
            for prefix, risk_score in sorted(CENTRAL_IP_PREFIX_RISK.items())
        ],
        "recentEvents": FEDERATED_EVENTS,
    }
