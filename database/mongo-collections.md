# MongoDB Collections

MongoDB stores append-only operational records that do not belong in the transaction ledger.

## `audit_events`

```json
{
  "_id": "ObjectId",
  "traceId": "9f09d7",
  "actor": "decision-service",
  "action": "BLOCK",
  "entityType": "Transaction",
  "entityId": "TXN-20260428-0001",
  "payloadHash": "sha256:...",
  "metadata": {
    "bankId": "BANK001",
    "modelVersion": "risk-fusion-v1"
  },
  "createdAt": "2026-04-28T10:30:00Z"
}
```

Indexes:

```javascript
db.audit_events.createIndex({ traceId: 1 })
db.audit_events.createIndex({ entityType: 1, entityId: 1 })
db.audit_events.createIndex({ createdAt: -1 })
```

## `humobot_analyses`

```json
{
  "_id": "ObjectId",
  "userId": "U001",
  "inputType": ["message", "url", "screenshot"],
  "normalizedText": "kyc blocked urgent otp",
  "scamScore": 0.78,
  "decision": "HIGH_RISK_SCAM",
  "warnings": ["Message contains scam signal: otp"],
  "createdAt": "2026-04-28T10:30:00Z"
}
```

## `model_events`

```json
{
  "_id": "ObjectId",
  "eventType": "FEDERATED_UPDATE_ACCEPTED",
  "bankId": "BANK001",
  "modelVersion": "bank-xgb-v14",
  "aggregationRound": "fl-2026042810",
  "sampleCount": 20000,
  "createdAt": "2026-04-28T10:30:00Z"
}
```
