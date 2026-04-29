package com.bharatshield.blacklist.service;

import com.bharatshield.blacklist.dto.BlacklistCheckResponse;
import com.bharatshield.blacklist.entity.BlacklistEntry;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class BlacklistService {
    private static final Logger log = LoggerFactory.getLogger(BlacklistService.class);
    private static final String APP = "BharatShield";
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public BlacklistService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public BlacklistEntry add(String userId, String reason, String source) {
        BlacklistEntry entry = new BlacklistEntry(
                userId,
                reason == null || reason.isBlank() ? "Fraud signal detected" : reason,
                source == null || source.isBlank() ? "manual" : source,
                Instant.now()
        );
        try {
            redisTemplate.opsForValue().set(key(userId), objectMapper.writeValueAsString(entry));
        } catch (Exception ex) {
            log.warn("Blacklist write failed for userId={}", userId, ex);
            throw new IllegalStateException("Blacklist storage unavailable");
        }
        return entry;
    }

    public BlacklistCheckResponse check(String userId) {
        Optional<BlacklistEntry> entry = find(userId);
        return new BlacklistCheckResponse(APP, userId, entry.isPresent(), entry.orElse(null));
    }

    public Optional<BlacklistEntry> find(String userId) {
        try {
            String payload = redisTemplate.opsForValue().get(key(userId));
            if (payload == null || payload.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(payload, BlacklistEntry.class));
        } catch (Exception ex) {
            log.warn("Blacklist read failed for userId={}; treating as miss", userId, ex);
            return Optional.empty();
        }
    }

    private String key(String userId) {
        return "user:blacklist:" + userId;
    }
}
