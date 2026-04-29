package com.bharatshield.service;

import com.bharatshield.entity.FraudDecision;
import com.bharatshield.entity.Transaction;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TransactionEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(TransactionEventPublisher.class);
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final boolean enabled;

    public TransactionEventPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                     ObjectMapper objectMapper,
                                     @Value("${app.kafka.enabled:true}") boolean enabled) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
    }

    public void transactionInitiated(Transaction transaction) {
        publish("transaction.initiated", transaction.getId().toString(), Map.of(
                "traceId", traceId(),
                "transactionId", transaction.getId(),
                "userId", transaction.getUserId(),
                "amount", transaction.getAmount(),
                "beneficiaryId", transaction.getBeneficiaryId()
        ));
    }

    public void decisionApplied(Transaction transaction, FraudDecision decision) {
        publish("decision.applied", transaction.getId().toString(), Map.of(
                "traceId", traceId(),
                "transactionId", transaction.getId(),
                "decision", decision.getDecision().name(),
                "riskLevel", decision.getRiskLevel().name(),
                "riskScore", decision.getRiskScore()
        ));
        if ("BLOCK".equals(decision.getDecision().name())) {
            fraudDetected(transaction, decision);
        }
    }

    public void fraudDetected(Transaction transaction, FraudDecision decision) {
        publish("fraud-detected-topic", transaction.getUserId(), Map.of(
                "traceId", traceId(),
                "transactionId", transaction.getId(),
                "bankId", transaction.getBankId(),
                "userId", transaction.getUserId(),
                "beneficiaryId", transaction.getBeneficiaryId(),
                "decision", decision.getDecision().name(),
                "riskLevel", decision.getRiskLevel().name(),
                "riskScore", decision.getRiskScore()
        ));
    }

    private void publish(String topic, String key, Map<String, Object> payload) {
        if (!enabled) {
            return;
        }
        try {
            kafkaTemplate.send(topic, key, objectMapper.writeValueAsString(payload));
        } catch (Exception ex) {
            log.warn("Kafka publish failed for topic {}", topic, ex);
        }
    }

    private String traceId() {
        String traceId = MDC.get("traceId");
        return traceId == null ? "system" : traceId;
    }
}
