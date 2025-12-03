package com.bensystems.transaction_alert_system.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.bensystems.transaction_alert_system.model.AuditLog;
import com.bensystems.transaction_alert_system.repository.AuditLogRepository;
import com.bensystems.transaction_alert_system.service.AuditLogService;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public AuditLog recordAction(Long userId, String action, String details) {
        AuditLog log = new AuditLog();
        com.bensystems.transaction_alert_system.model.User user = new com.bensystems.transaction_alert_system.model.User();
        user.setId(userId);
        log.setUser(user);
        try {
            com.bensystems.transaction_alert_system.enums.AuditAction a = com.bensystems.transaction_alert_system.enums.AuditAction
                    .valueOf(action);
            log.setAction(a);
        } catch (IllegalArgumentException ex) {
            // default to UNDEFINED - use a string message instead
            // leave action null or set to a default if there is an enum value
        }
        log.setDescription(details);
        return auditLogRepository.save(log);
    }

    @Override
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAll();
    }

    @Override
    public List<AuditLog> getLogsByUser(Long userId) {
        return auditLogRepository.findByUserId(userId);
    }

    @Override
    public List<AuditLog> getLogsByDateRange(LocalDate start, LocalDate end) {
        LocalDateTime s = start.atStartOfDay();
        LocalDateTime e = end.atTime(LocalTime.MAX);
        return auditLogRepository.findByCreatedAtBetween(s, e);
    }
}
