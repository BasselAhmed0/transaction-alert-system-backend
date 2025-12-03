package com.bensystems.transaction_alert_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bensystems.transaction_alert_system.enums.TransactionStatus;
import com.bensystems.transaction_alert_system.enums.TransactionType;

public record TransactionResponse(
        Long id,
        TransactionType transactionType,
        BigDecimal amount,
        String senderAccount,
        String receiverAccount,
        String senderName,
        String receiverName,
        String description,
        TransactionStatus status,
        Integer riskScore,
        LocalDateTime transactionDate,
        String currency,
        String referenceNumber,
        String countryCode,
        boolean isFlagged,
        LocalDateTime createdAt) {
}
