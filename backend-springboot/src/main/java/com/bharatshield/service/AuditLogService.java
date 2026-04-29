package com.bharatshield.service;

import com.bharatshield.entity.AuditLog;
import com.bharatshield.mongo.AuditEventDocument;
import com.bharatshield.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class AuditLogService {
    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);
    private final AuditLogRepository repository;
    private final MongoTemplate mongoTemplate;
    private final boolean mongoAuditEnabled;

    public AuditLogService(AuditLogRepository repository,
                           MongoTemplate mongoTemplate,
                           @Value("${app.mongo-audit.enabled:true}") boolean mongoAuditEnabled) {
        this.repository = repository;
        this.mongoTemplate = mongoTemplate;
        this.mongoAuditEnabled = mongoAuditEnabled;
    }

    public void log(String actor, String action, String entityType, String entityId) {
        repository.save(new AuditLog(actor, action, entityType, entityId));
        if (!mongoAuditEnabled) {
            return;
        }
        String traceId = traceId();
        CompletableFuture.runAsync(() -> {
            try {
            mongoTemplate.save(new AuditEventDocument(
                    traceId,
                    actor,
                    action,
                    entityType,
                    entityId,
                    Map.of("source", "backend-springboot")
            ));
            } catch (Exception ex) {
                log.warn("Mongo audit mirror failed for {} {}", entityType, entityId, ex);
            }
        });
    }

    private String traceId() {
        String traceId = MDC.get("traceId");
        return traceId == null ? "system" : traceId;
    }
}
