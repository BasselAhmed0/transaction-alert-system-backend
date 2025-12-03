package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.AlertSeverity;
import com.bensystems.transaction_alert_system.enums.AlertStatus;

import java.time.LocalDateTime;

public record AlertReport(
        Long alertId,
        String assignedTo,
        AlertSeverity severity,
        AlertStatus status,
        LocalDateTime createdAt) {
}