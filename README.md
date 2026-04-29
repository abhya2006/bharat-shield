# BharatShield

Production-shaped real-time fintech fraud prevention platform using Spring Boot, Python FastAPI, React, MySQL, MongoDB, Neo4j, Redis, Kafka, Docker, and Kubernetes.

## What This Project Demonstrates

- Real-time fraud detection before transaction completion
- Adaptive risk scoring with explainable reasons
- Pre-transaction intervention: `ALLOW`, `CHALLENGE`, `BLOCK`
- High-value genuine payments are challenged, not blindly blocked
- Fraud Twin synthetic transaction generation
- Behavior and scam detection through Humo Bot
- Self-learning feedback endpoint for analyst review
- Audit logging and deployment-ready service boundaries
- Graph intelligence and federated learning hooks
- Production API contracts for `/transaction/process`, `/risk/evaluate`, `/decision/apply`, `/humobot/analyze`, and `/federated/update`
- JWT/API-key security at the gateway and internal service-key security between Spring Boot and the Python ML engine

## 12 Fraud Intelligence Features

| # | Feature | Example Signal |
|---:|---|---|
| 1 | Transaction amount | High-value payment needs step-up verification |
| 2 | Transaction velocity | Many payments in the last 10 minutes |
| 3 | Daily exposure | User has crossed normal daily transfer volume |
| 4 | Device fingerprint | Unknown or rooted/emulated device |
| 5 | Device age | Newly observed device |
| 6 | Beneficiary history | First payment to a new beneficiary |
| 7 | Beneficiary age | Beneficiary added recently |
| 8 | Geo intelligence | Payment location differs from user home city |
| 9 | IP reputation | Suspicious IP range or masked location |
| 10 | Graph risk | Beneficiary receives funds from many unrelated users |
| 11 | Identity intelligence | SIM swap or risky payee tier |
| 12 | HumoBot social-engineering signals | OTP, KYC blocked, suspicious URL, screen-share request |

## Architecture

```text
Bank / UPI Channel
  -> API Gateway / Spring Boot
  -> transaction-service
  -> bank submodel-service
  -> Python mainmodel-service
  -> graph-service / Neo4j
  -> decision-service
  -> MySQL + MongoDB audit + Redis cache + Kafka events
```

Full architecture and API contracts are in [`docs/architecture.md`](docs/architecture.md).
Production-readiness details are in [`docs/production-readiness.md`](docs/production-readiness.md).
B2B deployment checklist is in [`docs/b2b-deployment-checklist.md`](docs/b2b-deployment-checklist.md).

## Services

| Service | Port | Purpose |
|---|---:|---|
| React frontend | 5173 | Fraud dashboard and demo console |
| Spring Boot backend | 8080 | API gateway, transactions, decisions, feedback, dashboard APIs |
| Python fraud engine | 8000 | Risk scoring, Isolation Forest anomaly detection, scam detection, synthetic fraud |
| MySQL | 3306 | Persistent transaction and decision storage |
| MongoDB | 27017 | Audit trails, HumoBot analyses, model events |
| Neo4j | 7474/7687 | Fraud graph and ring detection |
| Redis | 6379 | Low-latency feature and decision caching |
| Kafka | 9092 | Event streaming |

## Run With Docker

```bash
docker compose up --build
```

Then open:

```text
http://localhost:5173
```

Dashboard login:

```text
Username: admin@bharatshield.gov.in
Password: Bharat@123
```

Other demo users:

```text
analyst@bharatshield.gov.in
engineer@bharatshield.gov.in
admin@hdfc.com
analyst@icici.com
analyst@sbi.co.in
```

These users are persisted in MySQL table `auth_users` and are seeded automatically on backend startup.

MySQL Workbench connection:

```text
Host: localhost
Port: 3307
Database: bharatshield
Username: root
Password: Abhay@@07
```

## Demo Flow

1. Open the dashboard.
2. Click `Normal UPI`, then `Score Transaction`.
3. Click `High Amount`, then `Score Transaction`.
4. Click `Fraud Ring`, then `Score Transaction`.
5. The system will show different risk scores and decisions.

Expected result:

```text
Normal UPI -> ALLOW
High Amount -> CHALLENGE
Fraud Ring -> BLOCK
```

## Main Spring Boot APIs

```text
GET  /api/health
POST /auth/login
POST /v1/payments/pre-authorize
POST /api/transactions/score
POST /transaction/process
POST /risk/evaluate
POST /decision/apply
POST /humobot/analyze
POST /federated/update
GET  /api/transactions
GET  /api/transactions/{id}
GET  /api/dashboard/summary
POST /api/feedback
POST /api/humo-bot/check
```

## Main Python APIs

```text
GET  /health
POST /predict
POST /risk/evaluate
POST /detect-scam
POST /humobot/analyze
POST /generate-synthetic-fraud
POST /federated/update
POST /retrain
```

## Kubernetes

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/mysql.yaml
kubectl apply -f k8s/infra.yaml
kubectl apply -f k8s/fraud-engine.yaml
kubectl apply -f k8s/backend.yaml
kubectl apply -f k8s/frontend.yaml
kubectl apply -f k8s/hpa.yaml
```

## Sample Fraud Request

```json
{
  "userId": "U003",
  "amount": 95000,
  "beneficiaryId": "MULE900",
  "deviceId": "D-MULE-01",
  "ipAddress": "185.10.1.4",
  "location": "Unknown",
  "paymentMode": "UPI"
}
```

Expected decision:

```json
{
  "riskScore": 1.0,
  "riskLevel": "CRITICAL",
  "decision": "BLOCK",
  "reasons": [
    "Critical transaction amount",
    "Device is not previously used by this user",
    "Beneficiary is new for this user",
    "Beneficiary is linked to suspicious activity"
  ]
}
```

## Security Headers

Most backend APIs require:

```text
X-API-Key: bharatshield-demo-key
```

The Python ML service is protected behind the Spring backend and requires:

```text
X-Internal-Service-Key: bharatshield-internal-dev-key
```

Health endpoints remain public for container health checks.

## Production Hardening Roadmap

- Replace open development security with JWT and RBAC policies
- Add encrypted PII columns and key management
- Add Neo4j runtime service and graph queries
- Add model registry and versioned model deployment
- Add CI/CD pipeline and container image scanning
- Add Flower-based federated learning between simulated bank nodes
