package com.bensystems.transaction_alert_system.dto;

import java.time.LocalDateTime;

public record AuditLogResponse(
                Long id,
                Long userId,
                String username,
                String action,
                String entityType,
                Long entityId,
                String description,
                String ipAddress,
                String userAgent,
                String requestMethod,
                String requestUrl,
                Integer statusCode,
                LocalDateTime createdAt) {
}
