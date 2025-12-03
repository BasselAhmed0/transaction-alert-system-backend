package com.bensystems.transaction_alert_system.dto;

import java.math.BigDecimal;

public record DashboardStatsResponse(
        long totalTransactionsToday,
        long activeAlertsCount,
        long criticalAlertsCount,
        BigDecimal totalTransactionValue,
        BigDecimal averageTransactionAmount,
        double averageRiskScore) {
}
