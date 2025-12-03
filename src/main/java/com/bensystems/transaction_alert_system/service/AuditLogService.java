package com.bensystems.transaction_alert_system.service;

import java.time.LocalDate;
import java.util.List;

import com.bensystems.transaction_alert_system.model.AuditLog;

public interface AuditLogService {
    AuditLog recordAction(Long userId, String action, String details);

    List<AuditLog> getAllLogs();

    List<AuditLog> getLogsByUser(Long userId);

    List<AuditLog> getLogsByDateRange(LocalDate start, LocalDate end);

}
