package com.bharatshield.service;

import com.bharatshield.dto.FraudPredictionResponse;
import com.bharatshield.dto.FederatedUpdateRequest;
import com.bharatshield.dto.FederatedUpdateResponse;
import com.bharatshield.dto.HumoBotRequest;
import com.bharatshield.dto.HumoBotResponse;
import com.bharatshield.dto.TransactionRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class PythonFraudClient {
    private final WebClient webClient;
    private final String fraudEngineApiKey;

    public PythonFraudClient(WebClient.Builder builder,
                             @Value("${fraud.engine.url}") String fraudEngineUrl,
                             @Value("${fraud.engine.api-key}") String fraudEngineApiKey) {
        this.webClient = builder.baseUrl(fraudEngineUrl).build();
        this.fraudEngineApiKey = fraudEngineApiKey;
    }

    public FraudPredictionResponse predict(TransactionRequest request) {
        return webClient.post()
                .uri("/predict")
                .header("X-Internal-Service-Key", fraudEngineApiKey)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(FraudPredictionResponse.class)
                .timeout(Duration.ofMillis(3000))
                .onErrorReturn(new FraudPredictionResponse(
                        0.72,
                        "HIGH",
                        "CHALLENGE",
                        List.of("Fraud engine timeout/unavailable; fail-safe step-up verification required")
                ))
                .block();
    }

    public Map centralRegistry() {
        return webClient.get()
                .uri("/central/registry")
                .header("X-Internal-Service-Key", fraudEngineApiKey)
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofMillis(3000))
                .onErrorReturn(Map.of("blockedBeneficiaries", List.of(), "blockedDevices", List.of(), "blockedIpPrefixes", List.of(), "recentEvents", List.of()))
                .block();
    }

    public HumoBotResponse checkScam(HumoBotRequest request) {
        return webClient.post()
                .uri("/detect-scam")
                .header("X-Internal-Service-Key", fraudEngineApiKey)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(HumoBotResponse.class)
                .block();
    }

    public FederatedUpdateResponse federatedUpdate(FederatedUpdateRequest request) {
        return webClient.post()
                .uri("/federated/update")
                .header("X-Internal-Service-Key", fraudEngineApiKey)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(FederatedUpdateResponse.class)
                .block();
    }
}
