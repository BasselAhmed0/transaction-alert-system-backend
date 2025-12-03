package com.bensystems.transaction_alert_system.dto;

public record AlertRuleSearchRequest(
        boolean isActive,
        String ruleType,
        int page,
        int size) {
}
