package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.AlertSeverity;

public record CreateAlertRequest(
        Long transactionId,
        String alertType,
        AlertSeverity severity,
        String description,
        String ruleTriggered) {
}
