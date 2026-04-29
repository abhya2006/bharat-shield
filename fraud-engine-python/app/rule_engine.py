from app.schemas import FraudPredictionRequest


SUSPICIOUS_IP_PREFIXES = ("185.", "103.99.", "45.88.", "91.240.")
KNOWN_USER_LOCATIONS = {
    "U001": "Delhi",
    "U002": "Mumbai",
    "U003": "Bengaluru",
    "U004": "Patna",
}
KNOWN_USER_DEVICES = {
    "U001": {"D101", "D102"},
    "U002": {"D201"},
    "U003": {"D301"},
    "U004": {"D401"},
}
KNOWN_USER_BENEFICIARIES = {
    "U001": {"B100", "B101"},
    "U002": {"B200"},
    "U003": {"B300"},
    "U004": {"B400"},
}
HIGH_RISK_BENEFICIARIES = {"MULE900", "B999", "SCAM777"}


def rule_score(request: FraudPredictionRequest) -> tuple[float, list[str]]:
    score = 0.0
    reasons: list[str] = []
    amount = float(request.amount)

    if amount >= 90000:
        score += 0.22
        reasons.append("High-value transaction requires step-up verification")
    elif amount >= 50000:
        score += 0.16
        reasons.append("Transaction amount is unusually high")
    elif amount >= 20000:
        score += 0.10
        reasons.append("Transaction amount is above normal retail pattern")

    if request.userDailyTotal and float(request.userDailyTotal) >= 150000:
        score += 0.12
        reasons.append("User daily transfer exposure is high")

    if request.transactionCountLast10Min and request.transactionCountLast10Min >= 5:
        score += 0.18
        reasons.append("High transaction velocity in the last 10 minutes")

    known_devices = KNOWN_USER_DEVICES.get(request.userId, set())
    if request.deviceId not in known_devices:
        score += 0.20
        reasons.append("Device is not previously used by this user")

    if request.deviceAgeDays is not None and request.deviceAgeDays <= 1:
        score += 0.12
        reasons.append("Device fingerprint is newly observed")

    known_beneficiaries = KNOWN_USER_BENEFICIARIES.get(request.userId, set())
    if request.beneficiaryId not in known_beneficiaries:
        score += 0.14
        reasons.append("Beneficiary is new for this user")

    if request.beneficiaryAgeDays is not None and request.beneficiaryAgeDays <= 1:
        score += 0.12
        reasons.append("Beneficiary was added recently")

    if request.beneficiaryId in HIGH_RISK_BENEFICIARIES:
        score += 0.30
        reasons.append("Beneficiary is linked to suspicious activity")

    if request.payeeRiskTier and request.payeeRiskTier.upper() in {"HIGH", "MULE", "SANCTIONED"}:
        score += 0.25
        reasons.append("Payee risk tier is elevated")

    if request.ipAddress and request.ipAddress.startswith(SUSPICIOUS_IP_PREFIXES):
        score += 0.22
        reasons.append("IP address belongs to a suspicious risk range")

    expected_location = KNOWN_USER_LOCATIONS.get(request.userId)
    if expected_location and request.location and request.location.lower() != expected_location.lower():
        score += 0.15
        reasons.append("Transaction location does not match user's usual city")

    if request.simSwapRecent:
        score += 0.22
        reasons.append("Recent SIM swap detected for the user")

    return min(score, 1.0), reasons
