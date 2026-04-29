package com.bharatshield.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Document("audit_events")
public class AuditEventDocument {
    @Id
    private String id;
    private String traceId;
    private String actor;
    private String action;
    private String entityType;
    private String entityId;
    private Map<String, Object> metadata;
    private Instant createdAt = Instant.now();

    public AuditEventDocument(String traceId, String actor, String action, String entityType, String entityId, Map<String, Object> metadata) {
        this.traceId = traceId;
        this.actor = actor;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.metadata = metadata;
    }

    public String getId() { return id; }
    public String getTraceId() { return traceId; }
    public String getActor() { return actor; }
    public String getAction() { return action; }
    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
    public Map<String, Object> getMetadata() { return metadata; }
    public Instant getCreatedAt() { return createdAt; }
}
