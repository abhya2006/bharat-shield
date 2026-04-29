package com.bharatshield.entity;

import com.bharatshield.enums.DecisionType;
import com.bharatshield.enums.RiskLevel;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "fraud_decisions")
public class FraudDecision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false)
    private Transaction transaction;
    private double riskScore;
    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel;
    @Enumerated(EnumType.STRING)
    private DecisionType decision;
    @Column(length = 2000)
    private String reasons;
    private Instant decidedAt = Instant.now();

    public Long getId() { return id; }
    public Transaction getTransaction() { return transaction; }
    public void setTransaction(Transaction transaction) { this.transaction = transaction; }
    public double getRiskScore() { return riskScore; }
    public void setRiskScore(double riskScore) { this.riskScore = riskScore; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public DecisionType getDecision() { return decision; }
    public void setDecision(DecisionType decision) { this.decision = decision; }
    public String getReasons() { return reasons; }
    public void setReasons(String reasons) { this.reasons = reasons; }
    public Instant getDecidedAt() { return decidedAt; }
}
