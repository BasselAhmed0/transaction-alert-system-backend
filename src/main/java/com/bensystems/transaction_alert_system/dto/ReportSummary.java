package com.bensystems.transaction_alert_system.dto;

import java.math.BigDecimal;

public record ReportSummary(
        long totalUsers,
        long totalTransactions,
        long totalAlerts,
        long flaggedTransactions,
        BigDecimal totalTransactionVolume) {
}