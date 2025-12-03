package com.bensystems.transaction_alert_system.dto;

public record PaginationRequest(
        int page,
        int size,
        String sortBy,
        String sortDirection) {
}
