package com.bharatshield.service;

import com.bharatshield.dto.DashboardSummaryResponse;
import com.bharatshield.enums.TransactionStatus;
import com.bharatshield.repository.TransactionRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;

    public DashboardService(TransactionRepository transactionRepository, TransactionService transactionService) {
        this.transactionRepository = transactionRepository;
        this.transactionService = transactionService;
    }

    public DashboardSummaryResponse summary() {
        return summary(null);
    }

    public DashboardSummaryResponse summary(String bankId) {
        if (bankId == null || bankId.isBlank() || "BHARATSHIELD".equalsIgnoreCase(bankId)) {
            return globalSummary();
        }

        long allowed = transactionRepository.countByBankIdAndStatus(bankId, TransactionStatus.ALLOWED);
        long challenged = transactionRepository.countByBankIdAndStatus(bankId, TransactionStatus.CHALLENGED);
        long delayed = transactionRepository.countByBankIdAndStatus(bankId, TransactionStatus.DELAYED);
        long blocked = transactionRepository.countByBankIdAndStatus(bankId, TransactionStatus.BLOCKED);
        return new DashboardSummaryResponse(
                allowed + challenged + delayed + blocked,
                allowed,
                challenged,
                blocked,
                delayed,
                transactionService.recentForBankView(bankId)
        );
    }

    private DashboardSummaryResponse globalSummary() {
        return new DashboardSummaryResponse(
                transactionRepository.count(),
                transactionRepository.countByStatus(TransactionStatus.ALLOWED),
                transactionRepository.countByStatus(TransactionStatus.CHALLENGED),
                transactionRepository.countByStatus(TransactionStatus.BLOCKED),
                transactionRepository.countByStatus(TransactionStatus.DELAYED),
                transactionService.recent()
        );
    }
}
