package com.bharatshield.blacklist.kafka;

import com.bharatshield.blacklist.service.BlacklistService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class FraudDetectedConsumer {
    private static final Logger log = LoggerFactory.getLogger(FraudDetectedConsumer.class);
    private final BlacklistService blacklistService;
    private final ObjectMapper objectMapper;

    public FraudDetectedConsumer(BlacklistService blacklistService, ObjectMapper objectMapper) {
        this.blacklistService = blacklistService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "fraud-detected-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void onFraudDetected(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String userId = text(node, "userId");
            if (userId == null || userId.isBlank()) {
                log.warn("Ignoring fraud event without userId: {}", payload);
                return;
            }
            String reason = "Kafka fraud event transactionId=" + text(node, "transactionId");
            blacklistService.add(userId, reason, "fraud-detected-topic");
        } catch (Exception ex) {
            log.warn("Unable to process fraud-detected-topic event", ex);
        }
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }
}
