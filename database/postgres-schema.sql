CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  bank_id VARCHAR(32) NOT NULL,
  user_ref VARCHAR(96) NOT NULL,
  kyc_hash VARCHAR(128) NOT NULL,
  home_city VARCHAR(96),
  risk_tier VARCHAR(24) NOT NULL DEFAULT 'STANDARD',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE (bank_id, user_ref)
);

CREATE TABLE IF NOT EXISTS transactions (
  id BIGSERIAL PRIMARY KEY,
  transaction_ref VARCHAR(96) UNIQUE,
  external_request_id VARCHAR(128),
  bank_id VARCHAR(32),
  channel VARCHAR(32),
  user_id VARCHAR(96) NOT NULL,
  beneficiary_id VARCHAR(96) NOT NULL,
  device_id VARCHAR(96) NOT NULL,
  ip_address INET,
  location VARCHAR(120),
  payment_mode VARCHAR(32),
  amount NUMERIC(14,2) NOT NULL CHECK (amount > 0),
  currency CHAR(3) NOT NULL DEFAULT 'INR',
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_transactions_request_bank ON transactions(external_request_id, bank_id);
CREATE INDEX IF NOT EXISTS idx_transactions_user_created ON transactions(user_id, created_at DESC);

CREATE TABLE IF NOT EXISTS fraud_signals (
  id BIGSERIAL PRIMARY KEY,
  transaction_id BIGINT REFERENCES transactions(id) ON DELETE CASCADE,
  signal_type VARCHAR(64) NOT NULL,
  signal_value VARCHAR(256),
  severity VARCHAR(16) NOT NULL,
  weight NUMERIC(5,4) NOT NULL,
  source_service VARCHAR(64) NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS risk_scores (
  id BIGSERIAL PRIMARY KEY,
  transaction_id BIGINT REFERENCES transactions(id) ON DELETE CASCADE,
  local_risk_score NUMERIC(5,4) NOT NULL,
  global_risk_score NUMERIC(5,4) NOT NULL,
  fused_risk_score NUMERIC(5,4) NOT NULL,
  risk_level VARCHAR(24) NOT NULL,
  model_version VARCHAR(64) NOT NULL,
  decision VARCHAR(24) NOT NULL,
  explanation JSONB NOT NULL DEFAULT '[]'::jsonb,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS cases (
  id BIGSERIAL PRIMARY KEY,
  case_ref VARCHAR(96) UNIQUE NOT NULL,
  transaction_id BIGINT REFERENCES transactions(id),
  user_id VARCHAR(96) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
  priority VARCHAR(16) NOT NULL DEFAULT 'P2',
  assigned_to VARCHAR(96),
  evidence JSONB NOT NULL DEFAULT '{}'::jsonb,
  resolution VARCHAR(64),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS fraud_decisions (
  id BIGSERIAL PRIMARY KEY,
  transaction_id BIGINT UNIQUE REFERENCES transactions(id) ON DELETE CASCADE,
  risk_score DOUBLE PRECISION NOT NULL,
  risk_level VARCHAR(24) NOT NULL,
  decision VARCHAR(24) NOT NULL,
  reasons VARCHAR(2000),
  decided_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS analyst_feedback (
  id BIGSERIAL PRIMARY KEY,
  transaction_id BIGINT REFERENCES transactions(id),
  confirmed_fraud BOOLEAN NOT NULL DEFAULT FALSE,
  analyst_name VARCHAR(120),
  notes VARCHAR(2000),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS audit_logs (
  id BIGSERIAL PRIMARY KEY,
  actor VARCHAR(96) NOT NULL,
  action VARCHAR(96) NOT NULL,
  entity_type VARCHAR(64) NOT NULL,
  entity_id VARCHAR(96),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_transactions_user_created ON transactions(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_transactions_beneficiary ON transactions(beneficiary_id);
CREATE INDEX IF NOT EXISTS idx_risk_scores_decision ON risk_scores(decision, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_cases_status_priority ON cases(status, priority);

INSERT INTO users(bank_id, user_ref, kyc_hash, home_city, risk_tier)
VALUES
  ('BANK001', 'U001', 'sha256:demo-u001', 'Delhi', 'STANDARD'),
  ('BANK001', 'U002', 'sha256:demo-u002', 'Mumbai', 'STANDARD')
ON CONFLICT DO NOTHING;
