package com.bharatshield.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record TransactionResponse(
        Long transactionId,
        String requestId,
        String bankId,
        boolean preExecutionDecision,
        String userId,
        BigDecimal amount,
        String beneficiaryId,
        String status,
        double riskScore,
        String riskLevel,
        String decision,
        List<String> reasons,
        Instant createdAt
) {}
