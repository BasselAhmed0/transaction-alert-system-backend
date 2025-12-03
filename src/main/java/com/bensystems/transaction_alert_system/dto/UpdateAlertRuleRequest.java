package com.bensystems.transaction_alert_system.dto;

import java.math.BigDecimal;

import com.bensystems.transaction_alert_system.enums.AlertSeverity;

public record UpdateAlertRuleRequest(
        String description,
        AlertSeverity defaultSeverity,
        boolean isActive,
        BigDecimal thresholdAmount,
        Integer timeWindowMinutes,
        Integer transactionCountThreshold,
        Integer priority) {
}
