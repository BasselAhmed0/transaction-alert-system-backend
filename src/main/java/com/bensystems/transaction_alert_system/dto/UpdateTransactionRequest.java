package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.TransactionStatus;

public record UpdateTransactionRequest(
        TransactionStatus status,
        String description) {
}
