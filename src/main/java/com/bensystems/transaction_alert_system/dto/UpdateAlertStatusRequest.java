package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.AlertStatus;

public record UpdateAlertStatusRequest(
        AlertStatus status,
        String investigationNotes,
        String resolutionSummary) {
}
