CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  bank_id VARCHAR(32) NOT NULL,
  user_ref VARCHAR(96) NOT NULL,
  kyc_hash VARCHAR(128) NOT NULL,
  home_city VARCHAR(96),
  risk_tier VARCHAR(24) NOT NULL DEFAULT 'STANDARD',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_users_bank_ref (bank_id, user_ref)
);

CREATE TABLE IF NOT EXISTS auth_users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(160) NOT NULL UNIQUE,
  password_hash VARCHAR(120) NOT NULL,
  display_name VARCHAR(120) NOT NULL,
  role VARCHAR(64) NOT NULL,
  access_scope VARCHAR(32) NOT NULL,
  bank_id VARCHAR(32) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_auth_users_bank (bank_id)
);

CREATE TABLE IF NOT EXISTS transactions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  transaction_ref VARCHAR(96) UNIQUE,
  external_request_id VARCHAR(128),
  bank_id VARCHAR(32),
  channel VARCHAR(32),
  user_id VARCHAR(96) NOT NULL,
  beneficiary_id VARCHAR(96) NOT NULL,
  device_id VARCHAR(96) NOT NULL,
  ip_address VARCHAR(64),
  location VARCHAR(120),
  payment_mode VARCHAR(32),
  amount DECIMAL(14,2) NOT NULL,
  currency CHAR(3) NOT NULL DEFAULT 'INR',
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_transactions_request_bank (external_request_id, bank_id),
  INDEX idx_transactions_user_created (user_id, created_at)
);

CREATE TABLE IF NOT EXISTS fraud_decisions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  transaction_id BIGINT UNIQUE,
  risk_score DOUBLE NOT NULL,
  risk_level VARCHAR(24) NOT NULL,
  decision VARCHAR(24) NOT NULL,
  reasons VARCHAR(2000),
  decided_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_fraud_decision_tx FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS fraud_signals (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  transaction_id BIGINT,
  signal_type VARCHAR(64) NOT NULL,
  signal_value VARCHAR(256),
  severity VARCHAR(16) NOT NULL,
  weight DECIMAL(5,4) NOT NULL,
  source_service VARCHAR(64) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_signal_tx FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS risk_scores (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  transaction_id BIGINT,
  local_risk_score DECIMAL(5,4) NOT NULL,
  global_risk_score DECIMAL(5,4) NOT NULL,
  fused_risk_score DECIMAL(5,4) NOT NULL,
  risk_level VARCHAR(24) NOT NULL,
  model_version VARCHAR(64) NOT NULL,
  decision VARCHAR(24) NOT NULL,
  explanation JSON,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_risk_tx FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS cases (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  case_ref VARCHAR(96) UNIQUE NOT NULL,
  transaction_id BIGINT,
  user_id VARCHAR(96) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
  priority VARCHAR(16) NOT NULL DEFAULT 'P2',
  assigned_to VARCHAR(96),
  evidence JSON,
  resolution VARCHAR(64),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_case_tx FOREIGN KEY (transaction_id) REFERENCES transactions(id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  actor VARCHAR(96),
  action VARCHAR(96),
  entity_type VARCHAR(96),
  entity_id VARCHAR(96),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
