package com.bharatshield.dto;

import java.util.List;

public record DashboardSummaryResponse(
        long totalTransactions,
        long allowed,
        long challenged,
        long blocked,
        long delayed,
        List<TransactionResponse> recentTransactions
) {}
