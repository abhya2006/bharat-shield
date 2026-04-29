package com.bharatshield.dto;

import java.util.List;

public record FraudPredictionResponse(
        double riskScore,
        String riskLevel,
        String decision,
        List<String> reasons
) {}
