# BharatShield Production Architecture

## 1. High-Level Architecture

```mermaid
flowchart LR
  U["Customer / Bank Channel"] --> G["api-gateway"]
  G --> A["auth-service"]
  G --> T["transaction-service"]
  G --> H["humobot-service"]
  T --> K["Kafka: transaction.initiated"]
  T --> S["submodel-service per bank"]
  S --> M["mainmodel-service"]
  M --> GR["graph-service / Neo4j"]
  M --> D["decision-service"]
  D --> T
  D --> SQL["MySQL"]
  D --> MG["MongoDB audit logs"]
  D --> R["Redis feature cache"]
  H --> NLP["Transformer + OCR pipeline"]
  FL["federated-learning-service"] --> S
  S --> FL
```

Latency target for synchronous pre-execution blocking is less than 200 ms at p95:

| Stage | Target |
|---|---:|
| API gateway auth and validation | 15 ms |
| Bank sub-model feature fetch and local score | 45 ms |
| Central graph and anomaly intelligence | 70 ms |
| Risk fusion and decision | 20 ms |
| Persistence and Kafka event publish | async |

## 2. Microservices

| Service | Responsibility | Data Access |
|---|---|---|
| `auth-service` | JWT, bank API keys, RBAC, request signing, device attestation | Redis, MySQL users |
| `transaction-service` | Pre-execution transaction intake, idempotency, Kafka event publish, status lifecycle | MySQL, Kafka |
| `submodel-service` | Bank-local scoring from private transaction, device, and behavior data | Bank-local store only |
| `mainmodel-service` | Cross-bank risk intelligence, Isolation Forest, XGBoost, fraud twin simulation | Redis, model registry |
| `graph-service` | Fraud ring detection, shared device/IP/UPI graph features, community detection | Neo4j |
| `decision-service` | Risk fusion, `ALLOW` / `CHALLENGE` / `BLOCK`, controls and case creation | MySQL, MongoDB |
| `humobot-service` | UPI/URL/message/call/screenshot scam analysis with transformer NLP and OCR | MongoDB |
| `federated-learning-service` | Secure aggregation, model delta validation, round orchestration | MongoDB model events |
| `api-gateway` | Public routing, rate limits, auth enforcement, request trace IDs | Redis |

## 3. Folder Structure

```text
bharatshield/
  backend-springboot/
    src/main/java/com/bharatshield/
      controller/        # transaction, risk, decision, humobot, federated APIs
      dto/               # JSON contracts
      entity/            # MySQL persistence entities
      repository/        # JPA repositories
      service/           # orchestration and Python ML client
  fraud-engine-python/
    main.py              # FastAPI ML serving endpoints
    app/
      risk_engine.py     # risk fusion for Python model components
      anomaly_detector.py# sklearn Isolation Forest
      graph_risk_engine.py
      fraud_twin_engine.py
      behavior_scam_detector.py
      schemas.py
  database/
    mysql-schema.sql
    neo4j-constraints.cypher
    mongo-collections.md
  k8s/
    namespace.yaml
    mysql.yaml
    infra.yaml
    fraud-engine.yaml
    backend.yaml
    frontend.yaml
```

## 4. API Contracts

### `POST /transaction/process`

Request:

```json
{
  "userId": "U003",
  "beneficiaryId": "MULE900",
  "deviceId": "root-emu-01",
  "ipAddress": "185.10.1.4",
  "location": "Unknown",
  "paymentMode": "UPI",
  "amount": 95000
}
```

Response:

```json
{
  "transactionId": 1,
  "userId": "U003",
  "amount": 95000,
  "beneficiaryId": "MULE900",
  "status": "BLOCKED",
  "riskScore": 1.0,
  "riskLevel": "CRITICAL",
  "decision": "BLOCK",
  "reasons": ["Critical transaction amount", "Beneficiary is linked to suspicious activity"],
  "createdAt": "2026-04-28T10:30:00Z"
}
```

### `POST /risk/evaluate`

Returns the ML-only risk response without persisting a transaction.

```json
{
  "riskScore": 0.84,
  "riskLevel": "CRITICAL",
  "decision": "BLOCK",
  "reasons": ["Isolation Forest marks this transaction as outside learned normal behavior"],
  "modelVersion": "risk-fusion-v1",
  "components": {
    "bank_rules": 0.48,
    "isolation_forest": 0.2,
    "fraud_graph": 0.12,
    "identity_links": 0.04
  }
}
```

### `POST /decision/apply`

Request:

```json
{
  "localRiskScore": 0.62,
  "globalRiskScore": 0.81,
  "signals": ["geo_mismatch", "device_change", "mule_beneficiary"]
}
```

Response:

```json
{
  "fusedRiskScore": 0.77,
  "decision": "BLOCK",
  "riskLevel": "CRITICAL",
  "controls": ["freeze_transaction_before_execution", "open_case_for_fraud_ops"],
  "decidedAt": "2026-04-28T10:30:00Z"
}
```

### `POST /humobot/analyze`

Request:

```json
{
  "userId": "U001",
  "upiId": "kyc-refund-support@upi",
  "url": "https://bank-verify.xyz",
  "message": "Urgent KYC blocked. Share OTP.",
  "callDescription": "Caller asked for screen share",
  "screenshotBase64": "..."
}
```

Response:

```json
{
  "scamScore": 0.91,
  "decision": "HIGH_RISK_SCAM",
  "warnings": ["Message contains scam signal: otp"],
  "recommendedAction": "BLOCK_AND_REPORT"
}
```

### `POST /federated/update`

Request:

```json
{
  "bankId": "BANK001",
  "modelVersion": "bank-xgb-v14",
  "encryptedGradientSummary": {
    "tree_17_leaf_04": 0.021
  },
  "sampleCount": 20000
}
```

Response:

```json
{
  "status": "ACCEPTED",
  "aggregationRound": "fl-2026042810",
  "message": "Privacy-preserving model delta accepted for secure aggregation from BANK001",
  "acceptedAt": "2026-04-28T10:30:00Z"
}
```

## 5. ML Design

The bank sub-model stays inside each bank boundary and emits only scores, calibrated features, and encrypted federated-learning deltas. No raw account, device, message, or KYC data is shared centrally.

High-value transactions are not automatically blocked. BharatShield treats amount as one signal: a trusted user paying a known beneficiary from a known device and normal location receives `CHALLENGE`, while the same amount combined with mule graph risk, suspicious IP, new device, SIM swap, and velocity is `BLOCK`.

The main model combines:

| Component | Production Model |
|---|---|
| Local risk | XGBoost classifier per bank |
| Anomaly detection | sklearn Isolation Forest or autoencoder |
| Graph risk | Neo4j PageRank, Louvain/community detection, shared device/IP mule rings |
| Pattern matching | Rules for velocity, device change, geo mismatch, mule beneficiary, social engineering |
| Fraud Twin | Synthetic fraud replay to test thresholds before release |
| HumoBot | Transformer text classifier, URL reputation, OCR over screenshots |

## 7. Security Model

| Layer | Control |
|---|---|
| Public backend API | `X-API-Key` validation, CORS, request validation |
| Service-to-service ML calls | `X-Internal-Service-Key` between Spring Boot and FastAPI |
| Production identity | Replace demo API key with OAuth2/JWT, mTLS, and bank-scoped service accounts |
| Data privacy | No raw cross-bank data sharing; federated deltas only |
| Auditability | MySQL decisions plus MongoDB append-only audit events |

## 6. Deployment Plan

1. Build images for `backend-springboot`, `fraud-engine-python`, and `frontend-react`.
2. Deploy infrastructure: MySQL, MongoDB, Neo4j, Redis, Kafka.
3. Run database migrations and Neo4j constraints.
4. Deploy ML service with model artifacts mounted or pulled from a registry.
5. Deploy Spring gateway/backend services with HPA enabled.
6. Configure Kafka topics: `transaction.initiated`, `risk.evaluated`, `decision.applied`, `feedback.received`, `model.update.accepted`.
7. Enforce mTLS between services, encrypt PII fields, and ship audit events to MongoDB and SIEM.
8. Canary new model versions by bank and risk segment before full rollout.
