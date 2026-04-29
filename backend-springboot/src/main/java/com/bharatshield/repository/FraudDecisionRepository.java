package com.bharatshield.repository;

import com.bharatshield.entity.FraudDecision;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FraudDecisionRepository extends JpaRepository<FraudDecision, Long> {
    Optional<FraudDecision> findByTransactionId(Long transactionId);
}
