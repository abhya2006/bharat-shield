package com.bharatshield.repository;

import com.bharatshield.entity.Transaction;
import com.bharatshield.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    long countByStatus(TransactionStatus status);
    long countByBankIdAndStatus(String bankId, TransactionStatus status);
    List<Transaction> findTop20ByOrderByCreatedAtDesc();
    List<Transaction> findTop100ByOrderByCreatedAtDesc();
    Optional<Transaction> findFirstByExternalRequestIdAndBankIdOrderByCreatedAtDesc(String externalRequestId, String bankId);
}
