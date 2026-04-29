package com.bharatshield.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "analyst_feedback")
public class AnalystFeedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Transaction transaction;
    private boolean confirmedFraud;
    private String analystName;
    @Column(length = 1200)
    private String notes;
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Transaction getTransaction() { return transaction; }
    public void setTransaction(Transaction transaction) { this.transaction = transaction; }
    public boolean isConfirmedFraud() { return confirmedFraud; }
    public void setConfirmedFraud(boolean confirmedFraud) { this.confirmedFraud = confirmedFraud; }
    public String getAnalystName() { return analystName; }
    public void setAnalystName(String analystName) { this.analystName = analystName; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getCreatedAt() { return createdAt; }
}
