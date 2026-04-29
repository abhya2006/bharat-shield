package com.bharatshield.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransactionRequest(
        String requestId,
        String bankId,
        String channel,
        @NotBlank String userId,
        @NotBlank String beneficiaryId,
        @NotBlank String deviceId,
        String ipAddress,
        String location,
        String paymentMode,
        @NotNull @DecimalMin("1.00") BigDecimal amount,
        Integer transactionCountLast10Min,
        BigDecimal userDailyTotal,
        Integer deviceAgeDays,
        Integer beneficiaryAgeDays,
        Boolean simSwapRecent,
        String payeeRiskTier
) {}
