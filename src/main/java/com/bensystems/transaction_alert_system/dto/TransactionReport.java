package com.bensystems.transaction_alert_system.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.bensystems.transaction_alert_system.enums.TransactionType;
import com.bensystems.transaction_alert_system.enums.TransactionStatus;

public record TransactionReport(
        Long transactionId,
        String createdBy,
        BigDecimal amount,
        TransactionType type,
        TransactionStatus status,
        LocalDate date) {
}