package com.bharatshield.dto;

import java.time.Instant;
import java.util.List;

public record DecisionApplyResponse(
        double fusedRiskScore,
        String decision,
        String riskLevel,
        List<String> controls,
        Instant decidedAt
) {}
