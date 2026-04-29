package com.bharatshield.service;

import com.bharatshield.dto.*;
import com.bharatshield.entity.FraudDecision;
import com.bharatshield.entity.Transaction;
import com.bharatshield.enums.DecisionType;
import com.bharatshield.enums.RiskLevel;
import com.bharatshield.enums.TransactionStatus;
import com.bharatshield.repository.FraudDecisionRepository;
import com.bharatshield.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final FraudDecisionRepository decisionRepository;
    private final PythonFraudClient pythonFraudClient;
    private final AuditLogService auditLogService;
    private final TransactionEventPublisher eventPublisher;
    private final DecisionCacheService decisionCacheService;
    private final CentralBlacklistClient centralBlacklistClient;

    public TransactionService(TransactionRepository transactionRepository, FraudDecisionRepository decisionRepository,
                              PythonFraudClient pythonFraudClient, AuditLogService auditLogService,
                              TransactionEventPublisher eventPublisher, DecisionCacheService decisionCacheService,
                              CentralBlacklistClient centralBlacklistClient) {
        this.transactionRepository = transactionRepository;
        this.decisionRepository = decisionRepository;
        this.pythonFraudClient = pythonFraudClient;
        this.auditLogService = auditLogService;
        this.eventPublisher = eventPublisher;
        this.decisionCacheService = decisionCacheService;
        this.centralBlacklistClient = centralBlacklistClient;
    }

    @Transactional
    public TransactionResponse score(TransactionRequest request) {
        return score(request, request.requestId(), request.bankId());
    }

    @Transactional
    public TransactionResponse score(TransactionRequest request, String idempotencyKey, String headerBankId) {
        String requestId = firstNonBlank(idempotencyKey, request.requestId());
        String bankId = firstNonBlank(headerBankId, request.bankId(), "UNKNOWN_BANK");
        if (requestId != null && !requestId.isBlank()) {
            var existing = transactionRepository.findFirstByExternalRequestIdAndBankIdOrderByCreatedAtDesc(requestId, bankId);
            if (existing.isPresent()) {
                Transaction tx = existing.get();
                FraudDecision decision = decisionRepository.findByTransactionId(tx.getId()).orElse(null);
                auditLogService.log(bankId, "IDEMPOTENT_DECISION_REPLAY", "Transaction", tx.getId().toString());
                return toResponse(tx, decision);
            }
        }

        Transaction tx = new Transaction();
        tx.setExternalRequestId(requestId);
        tx.setBankId(bankId);
        tx.setChannel(firstNonBlank(request.channel(), request.paymentMode(), "UPI"));
        tx.setUserId(request.userId());
        tx.setBeneficiaryId(request.beneficiaryId());
        tx.setDeviceId(request.deviceId());
        tx.setIpAddress(request.ipAddress());
        tx.setLocation(request.location());
        tx.setPaymentMode(request.paymentMode());
        tx.setAmount(request.amount());
        tx = transactionRepository.save(tx);
        eventPublisher.transactionInitiated(tx);

        FraudPredictionResponse prediction = centralBlacklistClient.isBlacklisted(request)
                ? new FraudPredictionResponse(1.0, "CRITICAL", "BLOCK", List.of("Central blacklist hit; pre-execution block"))
                : pythonFraudClient.predict(request);
        DecisionType decisionType = DecisionType.valueOf(prediction.decision());
        tx.setStatus(toStatus(decisionType));

        FraudDecision decision = new FraudDecision();
        decision.setTransaction(tx);
        decision.setRiskScore(prediction.riskScore());
        decision.setRiskLevel(RiskLevel.valueOf(prediction.riskLevel()));
        decision.setDecision(decisionType);
        decision.setReasons(String.join("|", prediction.reasons()));
        decisionRepository.save(decision);
        decisionCacheService.cache(tx, decision);
        eventPublisher.decisionApplied(tx, decision);
        auditLogService.log(bankId, "PRE_EXECUTION_DECISION_" + decisionType, "Transaction", tx.getId().toString());
        return toResponse(tx, decision);
    }

    public List<TransactionResponse> recent() {
        return transactionRepository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(tx -> decisionRepository.findByTransactionId(tx.getId())
                        .map(decision -> toResponse(tx, decision))
                        .orElse(toResponse(tx, null)))
                .toList();
    }

    public List<TransactionResponse> recentForBankView(String bankId) {
        return transactionRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .map(tx -> decisionRepository.findByTransactionId(tx.getId())
                        .map(decision -> toResponse(tx, decision))
                        .orElse(toResponse(tx, null)))
                .filter(response -> bankId.equalsIgnoreCase(String.valueOf(response.bankId())))
                .limit(20)
                .toList();
    }

    public TransactionResponse get(Long id) {
        Transaction tx = transactionRepository.findById(id).orElseThrow();
        FraudDecision decision = decisionRepository.findByTransactionId(id).orElse(null);
        return toResponse(tx, decision);
    }

    private TransactionStatus toStatus(DecisionType decisionType) {
        return switch (decisionType) {
            case ALLOW -> TransactionStatus.ALLOWED;
            case CHALLENGE -> TransactionStatus.CHALLENGED;
            case BLOCK -> TransactionStatus.BLOCKED;
            case DELAY -> TransactionStatus.DELAYED;
        };
    }

    TransactionResponse toResponse(Transaction tx, FraudDecision decision) {
        List<String> reasons = decision == null || decision.getReasons() == null
                ? List.of()
                : Arrays.stream(decision.getReasons().split("\\|")).filter(s -> !s.isBlank()).toList();
        return new TransactionResponse(
                tx.getId(), tx.getExternalRequestId(), tx.getBankId(), true,
                tx.getUserId(), tx.getAmount(), tx.getBeneficiaryId(), tx.getStatus().name(),
                decision == null ? 0 : decision.getRiskScore(),
                decision == null ? "LOW" : decision.getRiskLevel().name(),
                decision == null ? "PENDING" : decision.getDecision().name(),
                reasons, tx.getCreatedAt()
        );
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
