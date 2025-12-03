package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.AlertSeverity;
import com.bensystems.transaction_alert_system.enums.AlertStatus;

public record AlertSearchRequest(
        AlertStatus status,
        AlertSeverity severity,
        Long assignedToId,
        String alertType,
        int page,
        int size) {
}
