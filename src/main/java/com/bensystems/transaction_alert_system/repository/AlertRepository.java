package com.bensystems.transaction_alert_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bensystems.transaction_alert_system.model.Alert;
import com.bensystems.transaction_alert_system.enums.AlertSeverity;
import com.bensystems.transaction_alert_system.enums.AlertStatus;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findBySeverity(AlertSeverity severity);

    List<Alert> findByStatus(AlertStatus status);

    List<Alert> findByAssignedToId(Long officerId);

    List<Alert> findByTransactionId(Long txId);

    long countByStatusIn(List<AlertStatus> statuses);

}
