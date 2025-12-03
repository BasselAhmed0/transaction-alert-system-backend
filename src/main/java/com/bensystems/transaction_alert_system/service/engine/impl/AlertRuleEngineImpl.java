package com.bensystems.transaction_alert_system.service.engine.impl;

import java.math.BigDecimal;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.service.engine.AlertRuleEngine;
import com.bensystems.transaction_alert_system.service.engine.RiskScoringEngine;
import com.bensystems.transaction_alert_system.service.engine.PatternDetectionEngine;

@Service
public class AlertRuleEngineImpl implements AlertRuleEngine {

    private final RiskScoringEngine riskScoringEngine;
    private final PatternDetectionEngine patternDetectionEngine;

    public AlertRuleEngineImpl(RiskScoringEngine riskScoringEngine, PatternDetectionEngine patternDetectionEngine) {
        this.riskScoringEngine = riskScoringEngine;
        this.patternDetectionEngine = patternDetectionEngine;
    }

    @Override
    public boolean evaluateTransaction(Transaction transaction) {
        if (transaction == null)
            return false;

        int score = riskScoringEngine.calculateRiskScore(transaction);
        transaction.setRiskScore(score);

        boolean triggered = shouldTriggerHighValueAlert(transaction)
                || shouldTriggerStructuringAlert(transaction)
                || shouldTriggerGeographicAlert(transaction.getCountryCode())
                || score >= 51;
        // Consider velocity/rapid sequence detection via PatternDetectionEngine
        if (!triggered && transaction.getSenderAccount() != null) {
            triggered = patternDetectionEngine.isRapidSequencePattern(transaction.getSenderAccount());
        }

        if (triggered) {
            transaction.setIsFlagged(true);
        }

        return triggered;
    }

    @Override
    public boolean shouldTriggerHighValueAlert(Transaction transaction) {
        if (transaction == null || transaction.getAmount() == null)
            return false;
        return transaction.getAmount().compareTo(BigDecimal.valueOf(10_000L)) > 0;
    }

    @Override
    public boolean shouldTriggerRapidTransactionAlert(String accountNumber) {
        // Placeholder: real implementation requires repository/time-window checks
        return false;
    }

    @Override
    public boolean shouldTriggerStructuringAlert(Transaction transaction) {
        if (transaction == null || transaction.getAmount() == null)
            return false;
        BigDecimal amt = transaction.getAmount();
        // simple structuring heuristic: amounts just below reporting thresholds
        return (amt.compareTo(BigDecimal.valueOf(4_900L)) >= 0 && amt.compareTo(BigDecimal.valueOf(10_000L)) < 0)
                || (amt.compareTo(BigDecimal.valueOf(9_900L)) >= 0 && amt.compareTo(BigDecimal.valueOf(10_000L)) < 0);
    }

    @Override
    public boolean shouldTriggerDormantAccountAlert(String accountNumber, Transaction transaction) {
        // Placeholder: requires account activity history
        return false;
    }

    @Override
    public boolean shouldTriggerGeographicAlert(String countryCode) {
        if (countryCode == null)
            return false;
        // basic high-risk country list (example)
        Set<String> highRisk = Set.of("IR", "KP", "SY", "SD", "CU");
        return highRisk.contains(countryCode.toUpperCase());
    }

    @Override
    public boolean shouldTriggerVelocityAlert(String accountNumber) {
        // Placeholder: requires aggregation of last 24h activity
        return false;
    }

    @Override
    public String getAlertDescription(String alertType) {
        if (alertType == null)
            return "Unknown alert";
        return switch (alertType) {
            case "HIGH_VALUE" -> "High value transaction exceeded threshold";
            case "STRUCTURING" -> "Possible structuring (multiple transactions just below reporting limit)";
            case "GEO" -> "Transaction coming from high-risk geography";
            case "VELOCITY" -> "High velocity of transactions for account";
            default -> "Alert: " + alertType;
        };
    }
}
