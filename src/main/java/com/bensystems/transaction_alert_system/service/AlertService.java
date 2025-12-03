package com.bensystems.transaction_alert_system.service;

import java.util.List;

import com.bensystems.transaction_alert_system.dto.AlertDTO;
import com.bensystems.transaction_alert_system.dto.UpdateAlertStatusRequest;
import com.bensystems.transaction_alert_system.enums.AlertSeverity;
import com.bensystems.transaction_alert_system.enums.AlertStatus;

/**
 * Service interface for alert management operations.
 * All methods return DTOs, never entities.
 */
public interface AlertService {

    AlertDTO createAlert(Long transactionId, String reason);

    AlertDTO getAlertById(Long id);

    List<AlertDTO> getAllAlerts();

    AlertDTO updateAlertStatus(Long id, UpdateAlertStatusRequest request);

    List<AlertDTO> getAlertsByUser(Long userId);

    List<AlertDTO> getAlertsBySeverity(AlertSeverity severity);

    List<AlertDTO> getAlertsByStatus(AlertStatus status);

    long countActiveAlerts();
}
