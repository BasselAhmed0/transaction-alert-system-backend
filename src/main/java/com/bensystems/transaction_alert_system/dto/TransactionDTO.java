package com.bensystems.transaction_alert_system.dto;

import java.math.BigDecimal;

import com.bensystems.transaction_alert_system.enums.TransactionStatus;
import com.bensystems.transaction_alert_system.enums.TransactionType;

public record TransactionDTO(Long id, BigDecimal amount, TransactionType transactionType, TransactionStatus status,
        boolean isFlagged) {
}
