def risk_level(score: float) -> str:
    if score >= 0.90:
        return "CRITICAL"
    if score >= 0.75:
        return "HIGH"
    if score >= 0.40:
        return "MEDIUM"
    return "LOW"


def decision(score: float) -> str:
    if score >= 0.82:
        return "BLOCK"
    if score >= 0.35:
        return "CHALLENGE"
    return "ALLOW"
