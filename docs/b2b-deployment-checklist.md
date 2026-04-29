# BharatShield B2B Deployment Checklist

## B2B Integration Flow

1. Bank or UPI app creates a transaction initiation id.
2. App calls `POST /v1/payments/pre-authorize` before debiting funds.
3. BharatShield returns `ALLOW`, `CHALLENGE`, `BLOCK`, or `DELAY`.
4. Bank executes payment only for `ALLOW`.
5. Bank performs OTP/biometric/intent verification for `CHALLENGE`.
6. Bank stops transaction and creates fraud case for `BLOCK`.
7. Decision, risk score, reasons, trace id, and audit events are stored.

## Demo Login Users

Main model / centralized BharatShield:

- `admin@bharatshield.gov.in` - Platform Admin
- `analyst@bharatshield.gov.in` - Intelligence Analyst
- `engineer@bharatshield.gov.in` - ML Engineer

Bank sub-model users:

- `admin@hdfc.com` - HDFC Bank Admin
- `analyst@icici.com` - ICICI Bank Analyst
- `analyst@sbi.co.in` - SBI Bank Analyst

Password for all demo users:

`Bharat@123`

## Cross-Bank Fraud Blocking Demo

1. Login as `analyst@sbi.co.in`.
2. Open the dashboard section `Cross-Bank Mule Blocking`.
3. Click `Report MULE777 from SBI`.
4. Central intelligence converts the risky payee into an anonymized risk token and shares only its risk score.
5. Logout.
6. Login as `admin@hdfc.com` or `analyst@icici.com`.
7. Click `Test HDFC Block` or `Test ICICI Block`.
8. The transaction is blocked before execution because the local bank sub-model consumes the central risk score.

This demonstrates the B2B network behavior: fraud discovered by one bank becomes protection for all connected banks without sharing raw customer data or exposing another bank's blocked account list.

## Required Headers

- `Authorization: Bearer <JWT>`
- `X-Bank-Id: <BANK_OR_PSP_ID>`
- `X-Idempotency-Key: <UNIQUE_PAYMENT_INIT_ID>`
- `X-Request-ID: <TRACE_ID>`

## Real-Time Readiness

- Synchronous decision endpoint is available for pre-execution blocking.
- Idempotency prevents duplicate scoring on app retry.
- ML timeout fails safe with `CHALLENGE`.
- Kafka emits transaction and decision events for async audit/training.
- Redis caches recent decisions and fast lookup state.

## B2B Scalability

- Scale `backend` replicas behind API gateway/load balancer.
- Scale `fraud-engine` replicas independently for ML inference load.
- Use Kafka partitions by `bankId` or `transactionId`.
- Use Redis for hot feature lookups and decision replay.
- Use managed MySQL with read replicas/backups for transaction persistence.
- Use managed MongoDB/Neo4j for audit and fraud graph workloads.
- Kubernetes HPA should scale on CPU, memory, and p95 latency.

## Before Real Deployment

- Replace demo JWT users with bank SSO/OIDC.
- Replace plain secrets with Vault or Kubernetes Secrets.
- Enable TLS/mTLS between bank gateway, backend, and fraud engine.
- Tokenize or hash user, UPI, device, IP, and beneficiary identifiers.
- Train calibrated model artifacts using real labeled fraud data.
- Connect real Neo4j graph features for mule account/device/IP rings.
- Add rate limits per bank and per channel.
- Add contract tests for each bank/UPI partner.
- Add dashboards for p50/p95 latency, block rate, challenge rate, and model drift.
- Run load test proving p95 decision latency below 200 ms.
