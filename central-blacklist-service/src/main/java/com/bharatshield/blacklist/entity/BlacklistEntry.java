package com.bharatshield.blacklist.entity;

import java.time.Instant;

public class BlacklistEntry {
    private String userId;
    private String reason;
    private String source;
    private Instant createdAt;

    public BlacklistEntry() {
    }

    public BlacklistEntry(String userId, String reason, String source, Instant createdAt) {
        this.userId = userId;
        this.reason = reason;
        this.source = source;
        this.createdAt = createdAt;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
