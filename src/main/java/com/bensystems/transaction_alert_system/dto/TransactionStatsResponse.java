package com.bensystems.transaction_alert_system.dto;

/**
 * Simple DTO to return basic transaction statistics.
 */
public record TransactionStatsResponse(int totalTransactions, int flaggedTransactions) {
}
