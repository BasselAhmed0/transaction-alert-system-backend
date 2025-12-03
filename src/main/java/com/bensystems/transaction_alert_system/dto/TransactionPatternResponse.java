package com.bensystems.transaction_alert_system.dto;

import java.time.LocalDateTime;

public record TransactionPatternResponse(
        Long id,
        String accountNumber,
        String patternType,
        Integer occurrenceCount,
        Integer riskLevel,
        LocalDateTime firstDetected,
        LocalDateTime lastDetected,
        String patternData,
        LocalDateTime createdAt) {
}
