package com.bensystems.transaction_alert_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bensystems.transaction_alert_system.model.TransactionPattern;
import java.util.List;

public interface TransactionPatternRepository extends JpaRepository<TransactionPattern, Long> {

    List<TransactionPattern> findByAccountNumber(String accountNumber);

    List<TransactionPattern> findByPatternType(String patternType);

    List<TransactionPattern> findByRiskLevelGreaterThan(Integer riskLevel);
}