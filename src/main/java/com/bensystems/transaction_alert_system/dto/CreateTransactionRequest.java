package com.bensystems.transaction_alert_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bensystems.transaction_alert_system.enums.TransactionType;

public record CreateTransactionRequest(
        TransactionType transactionType,
        BigDecimal amount,
        String senderAccount,
        String receiverAccount,
        String senderName,
        String receiverName,
        String description,
        LocalDateTime transactionDate,
        String currency,
        String referenceNumber,
        String countryCode) {
}
