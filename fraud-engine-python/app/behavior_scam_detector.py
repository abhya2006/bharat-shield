from app.schemas import HumoBotRequest, HumoBotResponse


SCAM_KEYWORDS = {
    "guaranteed profit": 0.25,
    "double your money": 0.30,
    "urgent": 0.10,
    "kyc blocked": 0.20,
    "remote access": 0.25,
    "screen share": 0.20,
    "otp": 0.18,
    "investment scheme": 0.20,
    "crypto bonus": 0.18,
}
SUSPICIOUS_DOMAINS = (".xyz", ".top", ".click", "bit.ly", "tinyurl")


def detect_scam(request: HumoBotRequest) -> HumoBotResponse:
    text = " ".join(filter(None, [request.message, request.callDescription])).lower()
    score = 0.0
    warnings: list[str] = []

    for phrase, weight in SCAM_KEYWORDS.items():
        if phrase in text:
            score += weight
            warnings.append(f"Message contains scam signal: {phrase}")

    if request.url and any(domain in request.url.lower() for domain in SUSPICIOUS_DOMAINS):
        score += 0.25
        warnings.append("URL uses a high-risk shortener or suspicious domain")

    if request.upiId and any(token in request.upiId.lower() for token in ("refund", "cashback", "support", "verify")):
        score += 0.18
        warnings.append("UPI ID uses social-engineering wording")

    if request.screenshotBase64:
        score += 0.08
        warnings.append("Screenshot received; OCR pipeline should extract text before final production decision")

    score = min(score, 1.0)
    if not warnings:
        warnings.append("No strong scam pattern detected")

    if score >= 0.65:
        decision = "HIGH_RISK_SCAM"
    elif score >= 0.35:
        decision = "VERIFY_BEFORE_PAYING"
    else:
        decision = "LOW_RISK"

    action = "BLOCK_AND_REPORT" if score >= 0.65 else "VERIFY_WITH_BANK" if score >= 0.35 else "PROCEED_WITH_CAUTION"
    return HumoBotResponse(scamScore=round(score, 2), decision=decision, warnings=warnings, recommendedAction=action)
