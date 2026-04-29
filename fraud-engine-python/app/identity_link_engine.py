from app.schemas import FraudPredictionRequest


def identity_link_score(request: FraudPredictionRequest) -> tuple[float, list[str]]:
    score = 0.0
    reasons: list[str] = []

    if request.userId.endswith("X") or request.beneficiaryId.endswith("X"):
        score += 0.12
        reasons.append("Identity link has incomplete verification marker")

    if request.ipAddress and request.deviceId and request.ipAddress.split(".")[0] in request.deviceId:
        score += 0.08
        reasons.append("Device and network fingerprint require additional verification")

    return min(score, 0.20), reasons
