package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.AlertSeverity;
import com.bensystems.transaction_alert_system.enums.AlertStatus;

public record AlertDTO(Long id, String description, AlertSeverity severity, AlertStatus status, Long transactionId) {
}
