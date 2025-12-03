package com.bensystems.transaction_alert_system.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        int status,
        String message,
        String error,
        String path,
        LocalDateTime timestamp,
        Map<String, String> details) {
}
