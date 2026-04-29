package com.bharatshield.service;

import com.bharatshield.entity.FraudDecision;
import com.bharatshield.entity.Transaction;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

@Service
public class DecisionCacheService {
    private static final Logger log = LoggerFactory.getLogger(DecisionCacheService.class);
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public DecisionCacheService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void cache(Transaction transaction, FraudDecision decision) {
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "transactionId", transaction.getId(),
                    "decision", decision.getDecision().name(),
                    "riskScore", decision.getRiskScore(),
                    "riskLevel", decision.getRiskLevel().name()
            ));
            redisTemplate.opsForValue().set("decision:" + transaction.getId(), payload, Duration.ofMinutes(15));
        } catch (Exception ex) {
            log.warn("Decision cache write failed for transaction {}", transaction.getId(), ex);
        }
    }
}
