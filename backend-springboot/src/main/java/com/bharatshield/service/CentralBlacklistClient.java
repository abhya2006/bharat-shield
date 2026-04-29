package com.bharatshield.service;

import com.bharatshield.dto.BlacklistCheckResponse;
import com.bharatshield.dto.TransactionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class CentralBlacklistClient {
    private static final Logger log = LoggerFactory.getLogger(CentralBlacklistClient.class);
    private final WebClient webClient;
    private final boolean enabled;

    public CentralBlacklistClient(WebClient.Builder builder,
                                  @Value("${central.blacklist.url:http://localhost:8090}") String blacklistUrl,
                                  @Value("${central.blacklist.enabled:true}") boolean enabled) {
        this.webClient = builder.baseUrl(blacklistUrl).build();
        this.enabled = enabled;
    }

    public boolean isBlacklisted(TransactionRequest request) {
        if (!enabled || request.userId() == null || request.userId().isBlank()) {
            return false;
        }
        try {
            BlacklistCheckResponse response = webClient.get()
                    .uri("/blacklist/check/{userId}", request.userId())
                    .retrieve()
                    .bodyToMono(BlacklistCheckResponse.class)
                    .block();
            return response != null && response.blacklisted();
        } catch (Exception ex) {
            log.warn("Central blacklist unavailable for userId={}; continuing existing fraud flow", request.userId(), ex);
            return false;
        }
    }
}
