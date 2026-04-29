package com.bharatshield.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FeedbackRequest(
        @NotNull Long transactionId,
        boolean confirmedFraud,
        @NotBlank String analystName,
        String notes
) {}
