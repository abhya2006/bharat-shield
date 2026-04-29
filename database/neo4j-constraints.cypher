CREATE CONSTRAINT user_id IF NOT EXISTS FOR (u:User) REQUIRE u.userId IS UNIQUE;
CREATE CONSTRAINT device_id IF NOT EXISTS FOR (d:Device) REQUIRE d.deviceId IS UNIQUE;
CREATE CONSTRAINT beneficiary_id IF NOT EXISTS FOR (b:Beneficiary) REQUIRE b.beneficiaryId IS UNIQUE;
CREATE CONSTRAINT ip_value IF NOT EXISTS FOR (ip:IpAddress) REQUIRE ip.value IS UNIQUE;
CREATE CONSTRAINT upi_id IF NOT EXISTS FOR (upi:UpiId) REQUIRE upi.value IS UNIQUE;
CREATE CONSTRAINT phone_hash IF NOT EXISTS FOR (p:Phone) REQUIRE p.hash IS UNIQUE;

CREATE INDEX transaction_ref IF NOT EXISTS FOR (t:Transaction) ON (t.transactionRef);
CREATE INDEX fraud_case_ref IF NOT EXISTS FOR (c:FraudCase) ON (c.caseRef);

// Relationship model:
// (:User)-[:INITIATED]->(:Transaction)-[:PAID_TO]->(:Beneficiary)
// (:Transaction)-[:USED_DEVICE]->(:Device)
// (:Transaction)-[:USED_IP]->(:IpAddress)
// (:Beneficiary)-[:LINKED_TO_UPI]->(:UpiId)
// (:Beneficiary)-[:SHARES_DEVICE|SHARES_IP|SHARES_PHONE]->(:Beneficiary)
// Fraud ring query example:
// MATCH (b1:Beneficiary)-[:SHARES_DEVICE|SHARES_IP*1..2]-(b2:Beneficiary)
// WHERE b1.beneficiaryId <> b2.beneficiaryId
// RETURN b1, b2 LIMIT 50;
