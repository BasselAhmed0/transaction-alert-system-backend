package com.bensystems.transaction_alert_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bensystems.transaction_alert_system.enums.TransactionStatus;
import com.bensystems.transaction_alert_system.enums.TransactionType;

public record TransactionSearchRequest(
        TransactionType transactionType,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        String senderAccount,
        String receiverAccount,
        TransactionStatus status,
        LocalDateTime startDate,
        LocalDateTime endDate,
        boolean isFlaggedOnly,
        Integer minRiskScore,
        Integer maxRiskScore,
        int page,
        int size) {
}
