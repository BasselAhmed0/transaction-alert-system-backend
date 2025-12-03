package com.bensystems.transaction_alert_system.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bensystems.transaction_alert_system.model.AuditLog;
import com.bensystems.transaction_alert_system.enums.AuditAction;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByUserId(Long userId);

    List<AuditLog> findByAction(AuditAction action);

    List<AuditLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

}
