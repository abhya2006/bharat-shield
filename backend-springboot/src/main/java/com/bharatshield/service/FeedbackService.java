package com.bharatshield.service;

import com.bharatshield.dto.FeedbackRequest;
import com.bharatshield.entity.AnalystFeedback;
import com.bharatshield.entity.Transaction;
import com.bharatshield.repository.FeedbackRepository;
import com.bharatshield.repository.TransactionRepository;
import org.springframework.stereotype.Service;

@Service
public class FeedbackService {
    private final FeedbackRepository feedbackRepository;
    private final TransactionRepository transactionRepository;
    private final AuditLogService auditLogService;

    public FeedbackService(FeedbackRepository feedbackRepository, TransactionRepository transactionRepository, AuditLogService auditLogService) {
        this.feedbackRepository = feedbackRepository;
        this.transactionRepository = transactionRepository;
        this.auditLogService = auditLogService;
    }

    public AnalystFeedback save(FeedbackRequest request) {
        Transaction transaction = transactionRepository.findById(request.transactionId()).orElseThrow();
        AnalystFeedback feedback = new AnalystFeedback();
        feedback.setTransaction(transaction);
        feedback.setConfirmedFraud(request.confirmedFraud());
        feedback.setAnalystName(request.analystName());
        feedback.setNotes(request.notes());
        AnalystFeedback saved = feedbackRepository.save(feedback);
        auditLogService.log(request.analystName(), "ANALYST_FEEDBACK", "Transaction", transaction.getId().toString());
        return saved;
    }
}
