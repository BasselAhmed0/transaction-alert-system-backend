package com.bensystems.transaction_alert_system.service.engine.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
// Using Stream.toList() directly (no Collectors required)

import org.springframework.stereotype.Service;

import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.repository.TransactionRepository;
import com.bensystems.transaction_alert_system.service.engine.PatternDetectionEngine;

@Service
public class PatternDetectionEngineImpl implements PatternDetectionEngine {

    private final TransactionRepository transactionRepository;

    public PatternDetectionEngineImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public List<String> detectPatterns(String accountNumber) {
        List<String> results = new ArrayList<>();
        if (accountNumber == null || accountNumber.isBlank())
            return results;
        if (isRapidSequencePattern(accountNumber))
            results.add("VELOCITY");
        // Additional pattern checks can run by scanning recent txs
        List<Transaction> recent = transactionRepository.findBySenderAccountOrderByTransactionDateDesc(accountNumber);
        if (!recent.isEmpty()) {
            var head = recent.get(0);
            if (isStructuringPattern(head))
                results.add("STRUCTURING");
            if (isRoundAmountPattern(head))
                results.add("ROUND_AMOUNT");
        }
        return results.stream().distinct().toList();
    }

    @Override
    public boolean isStructuringPattern(Transaction transaction) {
        if (transaction == null || transaction.getAmount() == null)
            return false;
        BigDecimal amt = transaction.getAmount();
        return (amt.compareTo(BigDecimal.valueOf(4_900L)) >= 0 && amt.compareTo(BigDecimal.valueOf(5_000L)) < 0)
                || (amt.compareTo(BigDecimal.valueOf(9_900L)) >= 0 && amt.compareTo(BigDecimal.valueOf(10_000L)) < 0);
    }

    @Override
    public boolean isRoundAmountPattern(Transaction transaction) {
        if (transaction == null || transaction.getAmount() == null)
            return false;
        BigDecimal amt = transaction.getAmount();
        // round if divisible by 1000 exactly
        try {
            return amt.remainder(BigDecimal.valueOf(1000L)).compareTo(BigDecimal.ZERO) == 0;
        } catch (Exception ex) {
            return false;
        }
    }

    @Override
    public boolean isRapidSequencePattern(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank())
            return false;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAgo = now.minusHours(1);
        List<Transaction> recent = transactionRepository.findBySenderAccountAndTransactionDateBetween(accountNumber,
                oneHourAgo, now);
        return recent.size() >= 5; // threshold
    }

    @Override
    public boolean isDormantAccountActivity(String accountNumber, Transaction transaction) {
        if (accountNumber == null || accountNumber.isBlank() || transaction == null)
            return false;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime thirtyDaysAgo = now.minusDays(30);
        List<Transaction> recent = transactionRepository.findBySenderAccountAndTransactionDateBetween(accountNumber,
                thirtyDaysAgo, now);
        if (recent.isEmpty()) {
            // dormant, check if this transaction is large
            return transaction.getAmount() != null && transaction.getAmount().compareTo(BigDecimal.valueOf(5_000L)) > 0;
        }
        return false;
    }

    @Override
    public void recordPattern(String accountNumber, String patternType, String details) {
        // Minimal implementation: persist to TransactionPatternRepository if needed
        // Keeping it intentionally small; detailed implementation may require a model &
        // DTO conversions
    }

    @Override
    public int getPatternRiskScore(String patternType) {
        return switch (patternType == null ? "" : patternType) {
            case "VELOCITY" -> 30;
            case "STRUCTURING" -> 30;
            case "ROUND_AMOUNT" -> 10;
            case "DORMANT" -> 25;
            default -> 0;
        };
    }
}
