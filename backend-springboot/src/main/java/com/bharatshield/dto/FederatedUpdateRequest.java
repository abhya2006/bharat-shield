package com.bharatshield.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

public record FederatedUpdateRequest(
        @NotBlank String bankId,
        @NotBlank String modelVersion,
        @NotNull Map<String, Double> encryptedGradientSummary,
        Integer sampleCount,
        List<String> suspiciousBeneficiaries,
        List<String> suspiciousDevices,
        List<String> suspiciousIpPrefixes
) {}
