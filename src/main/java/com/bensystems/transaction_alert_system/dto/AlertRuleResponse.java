package com.bensystems.transaction_alert_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bensystems.transaction_alert_system.enums.AlertSeverity;

public record AlertRuleResponse(
        Long id,
        String ruleName,
        String description,
        String ruleType,
        AlertSeverity defaultSeverity,
        boolean isActive,
        BigDecimal thresholdAmount,
        Integer timeWindowMinutes,
        Integer transactionCountThreshold,
        Integer priority,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
