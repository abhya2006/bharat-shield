package com.bharatshield.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record DecisionApplyRequest(
        @NotNull @DecimalMin("0.0") @DecimalMax("1.0") Double localRiskScore,
        @NotNull @DecimalMin("0.0") @DecimalMax("1.0") Double globalRiskScore,
        List<String> signals
) {}
