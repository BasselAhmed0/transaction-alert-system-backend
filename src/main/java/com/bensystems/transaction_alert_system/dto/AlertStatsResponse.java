package com.bensystems.transaction_alert_system.dto;

public record AlertStatsResponse(
        long totalAlertsCount,
        long openAlertsCount,
        long investigatingAlertsCount,
        long resolvedAlertsCount,
        long falsePositiveCount,
        long escalatedCount,
        long criticalAlertsCount,
        long highAlertsCount,
        long mediumAlertsCount,
        long lowAlertsCount) {
}
