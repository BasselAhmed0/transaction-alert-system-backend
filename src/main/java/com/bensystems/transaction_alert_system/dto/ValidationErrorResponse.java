package com.bensystems.transaction_alert_system.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ValidationErrorResponse(
        int status,
        String message,
        LocalDateTime timestamp,
        Map<String, List<String>> fieldErrors) {
}
