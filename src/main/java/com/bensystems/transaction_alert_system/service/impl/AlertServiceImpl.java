package com.bensystems.transaction_alert_system.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.bensystems.transaction_alert_system.dto.AlertDTO;
import com.bensystems.transaction_alert_system.dto.UpdateAlertStatusRequest;
import com.bensystems.transaction_alert_system.enums.AlertSeverity;
import com.bensystems.transaction_alert_system.enums.AlertStatus;
import com.bensystems.transaction_alert_system.exception.AlertNotFoundException;
import com.bensystems.transaction_alert_system.exception.TransactionNotFoundException;
import com.bensystems.transaction_alert_system.model.Alert;
import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.repository.AlertRepository;
import com.bensystems.transaction_alert_system.repository.TransactionRepository;
import com.bensystems.transaction_alert_system.service.AlertService;

/**
 * Service implementation for alert management operations.
 * This skeleton contains method stubs with descriptive TODOs.
 * Each method must validate inputs, work with repositories, map to DTOs, and
 * return DTO responses.
 */
@Service
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final TransactionRepository transactionRepository;

    // TODO: Add constructor injection for:
    // - AuditLogService auditLogService
    // - NotificationService notificationService

    public AlertServiceImpl(AlertRepository alertRepository, TransactionRepository transactionRepository) {
        this.alertRepository = alertRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public AlertDTO createAlert(Long transactionId, String reason) {
        if (transactionId == null || transactionId <= 0) {
            throw new TransactionNotFoundException("Transaction id is invalid");
        }
        // TODO: Validate transactionId is not null/negative
        Transaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found: " + transactionId));
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Reason must be provided");
        }
        Alert alert = new Alert();
        alert.setTransaction(tx);
        alert.setDescription(reason);
        // TODO: Create Alert entity with transaction, reason, and initial status (e.g.,
        // PENDING)
        alert.setAlertType("MANUAL");
        // Determine severity from transaction risk score as a simple heuristic
        int score = tx.getRiskScore() != null ? tx.getRiskScore() : 0;
        if (score >= 80) {
            alert.setSeverity(AlertSeverity.CRITICAL);
        } else if (score >= 60) {
            alert.setSeverity(AlertSeverity.HIGH);
        } else if (score >= 40) {
            alert.setSeverity(AlertSeverity.MEDIUM);
        } else {
            alert.setSeverity(AlertSeverity.LOW);
        }
        alert.setStatus(AlertStatus.OPEN);
        Alert saved = alertRepository.save(alert);
        return new AlertDTO(saved.getId(), saved.getDescription(), saved.getSeverity(), saved.getStatus(),
                saved.getTransaction().getId());
    }

    @Override
    public AlertDTO getAlertById(Long id) {
        if (id == null || id <= 0) {
            throw new AlertNotFoundException("Alert id is invalid");
        }
        // TODO: Validate id is not null/negative
        Alert a = alertRepository.findById(id).orElseThrow(() -> new AlertNotFoundException("Alert not found: " + id));
        return new AlertDTO(a.getId(), a.getDescription(), a.getSeverity(), a.getStatus(), a.getTransaction().getId());
    }

    @Override
    public List<AlertDTO> getAllAlerts() {
        List<Alert> all = alertRepository.findAll();
        return all.stream().map(a -> new AlertDTO(a.getId(), a.getDescription(), a.getSeverity(), a.getStatus(),
                a.getTransaction().getId())).toList();
    }

    @Override
    public AlertDTO updateAlertStatus(Long id, UpdateAlertStatusRequest request) {
        if (id == null || id <= 0) {
            throw new AlertNotFoundException("Alert id is invalid");
        }
        // TODO: Validate id is not null/negative
        Alert a = alertRepository.findById(id).orElseThrow(() -> new AlertNotFoundException("Alert not found: " + id));
        if (request == null || request.status() == null) {
            throw new IllegalArgumentException("Status must be provided");
        }
        a.setStatus(request.status());
        if (request.investigationNotes() != null) {
            a.setInvestigationNotes(request.investigationNotes());
        }
        if (request.resolutionSummary() != null) {
            a.setResolutionSummary(request.resolutionSummary());
            a.setResolvedAt(java.time.LocalDateTime.now());
        }
        Alert updated = alertRepository.save(a);
        return new AlertDTO(updated.getId(), updated.getDescription(), updated.getSeverity(), updated.getStatus(),
                updated.getTransaction().getId());
    }

    @Override
    public List<AlertDTO> getAlertsByUser(Long userId) {
        if (userId == null || userId <= 0) {
            return List.of();
        }
        // TODO: Validate userId is not null/negative
        List<Alert> results = alertRepository.findByAssignedToId(userId);
        return results.stream().map(a -> new AlertDTO(a.getId(), a.getDescription(), a.getSeverity(), a.getStatus(),
                a.getTransaction().getId())).toList();
    }

    @Override
    public List<AlertDTO> getAlertsBySeverity(AlertSeverity severity) {
        if (severity == null) {
            return List.of();
        }
        // TODO: Validate severity is not null
        List<Alert> results = alertRepository.findBySeverity(severity);
        return results.stream().map(a -> new AlertDTO(a.getId(), a.getDescription(), a.getSeverity(), a.getStatus(),
                a.getTransaction().getId())).toList();
    }

    @Override
    public List<AlertDTO> getAlertsByStatus(AlertStatus status) {
        if (status == null) {
            return List.of();
        }
        // TODO: Validate status is not null
        List<Alert> results = alertRepository.findByStatus(status);
        return results.stream().map(a -> new AlertDTO(a.getId(), a.getDescription(), a.getSeverity(), a.getStatus(),
                a.getTransaction().getId())).toList();
    }

    @Override
    public long countActiveAlerts() {
        java.util.List<AlertStatus> statuses = java.util.List.of(AlertStatus.OPEN, AlertStatus.INVESTIGATING);
        return alertRepository.countByStatusIn(statuses);
    }
}
