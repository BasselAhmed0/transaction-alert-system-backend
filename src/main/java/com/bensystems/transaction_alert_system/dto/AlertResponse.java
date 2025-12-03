package com.bensystems.transaction_alert_system.dto;

import java.time.LocalDateTime;

import com.bensystems.transaction_alert_system.enums.AlertSeverity;
import com.bensystems.transaction_alert_system.enums.AlertStatus;

public record AlertResponse(
        Long id,
        Long transactionId,
        String alertType,
        AlertSeverity severity,
        String description,
        String ruleTriggered,
        AlertStatus status,
        Long assignedToId,
        String assignedToUsername,
        String investigationNotes,
        String resolutionSummary,
        LocalDateTime resolvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
