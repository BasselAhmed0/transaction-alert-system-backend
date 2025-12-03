package com.bensystems.transaction_alert_system.dto;

import java.math.BigDecimal;

import com.bensystems.transaction_alert_system.enums.AlertSeverity;

public record CreateAlertRuleRequest(
        String ruleName,
        String description,
        String ruleType,
        AlertSeverity defaultSeverity,
        BigDecimal thresholdAmount,
        Integer timeWindowMinutes,
        Integer transactionCountThreshold,
        Integer priority) {
}
