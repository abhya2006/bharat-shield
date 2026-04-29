# BharatShield Integration Readiness

## Current Problems

- Security is demo-level API key based. Production banking integration needs OAuth2/JWT, mTLS, per-bank credentials, secret rotation, and strict RBAC.
- ML scoring is still demo/rule/anomaly oriented. Production needs trained model artifacts, calibration, drift checks, model registry, and approval workflow.
- Graph fraud intelligence is scaffolded, but real fraud-ring detection needs live UPI/payee/device/account graph data in Neo4j.
- Kafka events are published, but production consumers for audit, cases, feedback, and model training still need to be completed.
- Kubernetes manifests exist, but go-live needs TLS ingress, autoscaling, resource limits, secrets, persistent volumes, monitoring, and CI/CD.
- The dashboard is a fraud ops/demo dashboard, not an end-user UPI app screen.

## Production Integration Contract

UPI or banking apps should call BharatShield before fund transfer:

`POST /v1/payments/pre-authorize`

Required headers:

- `Authorization`: `Bearer <JWT>` from `/auth/login`
- `X-API-Key`: bank/API gateway credential, kept for demo/backward compatibility
- `X-Bank-Id`: bank or PSP id
- `X-Idempotency-Key`: unique transaction initiation id
- `X-Request-ID`: trace id, optional but recommended

Behavior:

- Returns a pre-execution decision: `ALLOW`, `CHALLENGE`, `BLOCK`, or `DELAY`.
- Same `X-Bank-Id` + `X-Idempotency-Key` returns the same saved decision.
- If the ML engine is slow or unavailable, BharatShield fails safe with `CHALLENGE`.
- The bank/UPI app should transfer money only when BharatShield returns `ALLOW`.
- `CHALLENGE` means OTP, biometric, device binding, or intent verification.
- `BLOCK` means do not execute the transaction; create a fraud case.

## Example

```powershell
$login = Invoke-RestMethod -Method POST -Uri "http://localhost:8080/auth/login" -ContentType "application/json" -Body (@{
  username = "admin"
  password = "Bharat@123"
} | ConvertTo-Json)

$headers = @{
  "Content-Type" = "application/json"
  "Authorization" = "Bearer $($login.accessToken)"
  "X-API-Key" = "bharatshield-demo-key"
  "X-Bank-Id" = "BANK_DEMO_001"
  "X-Idempotency-Key" = "upi-init-10001"
  "X-Request-ID" = "trace-10001"
}

$body = @{
  userId = "U001"
  beneficiaryId = "B100"
  deviceId = "D101"
  ipAddress = "49.36.1.10"
  location = "Delhi"
  paymentMode = "UPI"
  channel = "UPI"
  amount = 100000
} | ConvertTo-Json

Invoke-RestMethod -Method POST -Uri "http://localhost:8080/v1/payments/pre-authorize" -Headers $headers -Body $body
```

## Go-Live Work Remaining

1. Replace demo JWT credentials with OAuth2/OIDC provider integration + mTLS.
2. Encrypt/tokenize user, device, IP, UPI, and beneficiary identifiers.
3. Train/version real XGBoost/Isolation Forest model artifacts.
4. Connect Neo4j graph features to live mule/payee/device networks.
5. Add Kafka consumers for audit, case management, feedback, and retraining.
6. Add p95 latency dashboards, alerts, load tests, and SLOs under 200ms.
7. Add integration/contract tests for bank and UPI app flows.
8. Deploy on Kubernetes with HPA, secrets, TLS ingress, and persistent storage.
