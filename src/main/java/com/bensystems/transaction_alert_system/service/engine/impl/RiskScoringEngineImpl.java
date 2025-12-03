package com.bensystems.transaction_alert_system.service.engine.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.repository.TransactionRepository;
import com.bensystems.transaction_alert_system.service.engine.PatternDetectionEngine;
import com.bensystems.transaction_alert_system.service.engine.RiskScoringEngine;

@Service
public class RiskScoringEngineImpl implements RiskScoringEngine {

    private final TransactionRepository transactionRepository;
    private final PatternDetectionEngine patternDetectionEngine;

    public RiskScoringEngineImpl(TransactionRepository transactionRepository,
            PatternDetectionEngine patternDetectionEngine) {
        this.transactionRepository = transactionRepository;
        this.patternDetectionEngine = patternDetectionEngine;
    }

    @Override
    public int calculateRiskScore(Transaction transaction) {
        if (transaction == null)
            return 0;
        int score = 0;
        score += calculateAmountRiskFactor(transaction.getAmount());
        score += calculateFrequencyRiskFactor(transaction.getSenderAccount());
        score += calculatePatternRiskFactor(transaction);
        score += calculateGeographicRiskFactor(transaction.getCountryCode());
        if (score > 100)
            score = 100;
        if (score < 0)
            score = 0;
        return score;
    }

    @Override
    public int calculateAmountRiskFactor(BigDecimal amount) {
        if (amount == null)
            return 0;
        // note: previously unused cents variable, removed
        if (amount.compareTo(BigDecimal.valueOf(50_000L)) > 0)
            return 60;
        if (amount.compareTo(BigDecimal.valueOf(10_000L)) > 0)
            return 40;
        if (amount.compareTo(BigDecimal.valueOf(5_000L)) > 0)
            return 20;
        if (amount.compareTo(BigDecimal.valueOf(1_000L)) > 0)
            return 10;
        return 5;
    }

    @Override
    public int calculateFrequencyRiskFactor(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank())
            return 0;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime since = now.minusDays(1);
        List<Transaction> last24 = transactionRepository.findBySenderAccountAndTransactionDateBetween(accountNumber,
                since,
                now);
        int count = last24 == null ? 0 : last24.size();
        if (count > 10)
            return 40;
        if (count > 5)
            return 25;
        if (count > 2)
            return 10;
        return 0;
    }

    @Override
    public int calculatePatternRiskFactor(Transaction transaction) {
        if (transaction == null)
            return 0;
        int score = 0;
        List<String> patterns = patternDetectionEngine.detectPatterns(transaction.getSenderAccount());
        for (String p : patterns) {
            score += patternDetectionEngine.getPatternRiskScore(p);
        }
        return score;
    }

    @Override
    public int calculateGeographicRiskFactor(String countryCode) {
        if (countryCode == null || countryCode.isBlank())
            return 0;
        switch (countryCode.toUpperCase()) {
            case "IR", "KP", "SY", "SD", "CU":
                return 20;
            default:
                return 0;
        }
    }

    @Override
    public String getRiskLevel(int riskScore) {
        if (riskScore < 0)
            riskScore = 0;
        if (riskScore > 100)
            riskScore = 100;
        if (riskScore <= 25)
            return "LOW";
        if (riskScore <= 50)
            return "MEDIUM";
        if (riskScore <= 75)
            return "HIGH";
        return "CRITICAL";
    }
}
