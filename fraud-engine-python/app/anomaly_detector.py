import numpy as np
try:
    from sklearn.ensemble import IsolationForest
except ImportError:  # Local developer fallback; production image installs scikit-learn.
    IsolationForest = None

from app.schemas import FraudPredictionRequest


TRAINING_BASELINE = np.array([
    [350, 0, 1, 0],
    [900, 0, 1, 0],
    [1500, 0, 1, 0],
    [2500, 0, 1, 0],
    [5000, 0, 1, 0],
    [12000, 0, 0, 0],
    [18000, 0, 0, 0],
    [30000, 1, 0, 0],
    [65000, 1, 0, 1],
    [95000, 1, 0, 1],
], dtype=float)

if IsolationForest:
    ISOLATION_FOREST = IsolationForest(
        n_estimators=80,
        contamination=0.20,
        random_state=42,
    )
    ISOLATION_FOREST.fit(TRAINING_BASELINE)
else:
    ISOLATION_FOREST = None


def _feature_vector(request: FraudPredictionRequest) -> np.ndarray:
    amount = float(request.amount)
    masked_location = 1 if request.location and request.location.lower() in {"unknown", "vpn", "offshore"} else 0
    trusted_payment = 1 if request.paymentMode and request.paymentMode.upper() in {"UPI", "IMPS"} else 0
    suspicious_device = 1 if request.deviceId.lower().startswith(("emu", "root", "bot")) else 0
    return np.array([[amount, masked_location, trusted_payment, suspicious_device]], dtype=float)


def anomaly_score(request: FraudPredictionRequest) -> tuple[float, list[str]]:
    score = 0.0
    reasons: list[str] = []
    amount = float(request.amount)

    anomaly_prediction = -1 if amount >= 65000 else 1
    if ISOLATION_FOREST:
        anomaly_prediction = ISOLATION_FOREST.predict(_feature_vector(request))[0]
    if anomaly_prediction == -1:
        score += 0.20
        reasons.append("Isolation Forest marks this transaction as outside learned normal behavior")

    if request.paymentMode and request.paymentMode.upper() == "UPI" and amount > 75000:
        score += 0.08
        reasons.append("Large UPI transfer is unusual and needs verification")

    if request.location and request.location.lower() in {"unknown", "vpn", "offshore"}:
        score += 0.16
        reasons.append("Location has weak or masked trust signal")

    if request.deviceId.lower().startswith(("emu", "root", "bot")):
        score += 0.18
        reasons.append("Device fingerprint resembles automation or tampering")

    return min(score, 0.40), reasons
