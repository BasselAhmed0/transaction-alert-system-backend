package com.bensystems.transaction_alert_system.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
// imports are cleaned up below
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.validation.Valid;
import java.util.Map;
import com.bensystems.transaction_alert_system.service.AlertService;
import com.bensystems.transaction_alert_system.enums.AlertSeverity;
import com.bensystems.transaction_alert_system.enums.AlertStatus;
import com.bensystems.transaction_alert_system.dto.AlertDTO;
import com.bensystems.transaction_alert_system.dto.CreateAlertRequest;
import com.bensystems.transaction_alert_system.dto.UpdateAlertStatusRequest;
import com.bensystems.transaction_alert_system.dto.ApiResponse;

/**
 * Alert management endpoints for viewing, assigning, investigating, and
 * resolving alerts.
 * 
 * Beginner TODO guidance for AlertController (step-by-step):
 * - Each endpoint should be a single controller method. Keep controllers
 * thin: call a service (AlertService) to do business logic.
 * - Use @GetMapping/@PutMapping/@PostMapping as appropriate.
 * - Use @PathVariable for IDs and @RequestParam for filters (page, size).
 * - Use @Valid @RequestBody for request bodies and add field validation in
 * request DTOs (e.g., @NotNull, @Size).
 * - Protect endpoints with @PreAuthorize: e.g.
 * - list/inspect
 * alerts: @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER','ADMIN')")
 * - assign: @PreAuthorize("hasRole('ADMIN')")
 * - status
 * changes/investigation: @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER','ADMIN')")
 * - Return results wrapped in ApiResponse.ok(data, "message").
 *
 * Implementation checklist (copy this into each method):
 * 1) Write method signature and mapping with @PreAuthorize.
 * 2) Validate input params (@RequestParam/@Valid).
 * 3) Call AlertService method (e.g., alertService.findAlerts(filter,
 * pageable)).
 * 4) Map domain model to DTO if needed.
 * 5) Return ResponseEntity.ok(ApiResponse.ok(result, "description")).
 *
 * Example: assign endpoint
 * @PutMapping("/{id}/assign")
 * @PreAuthorize("hasRole('ADMIN')")
 * public ResponseEntity<ApiResponse<AlertResponse>> assign(@PathVariable Long
 * id,
 * 
 * @Valid @RequestBody AssignAlertRequest req) {
 *        var alert = alertService.assignAlert(id, req.assignedToUserId());
 *        return ResponseEntity.ok(ApiResponse.ok(alert, "Assigned"));
 *        }
 */
@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private final AlertService alertService;

    public AlertController(com.bensystems.transaction_alert_system.service.AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER','ADMIN')")
    public ResponseEntity<ApiResponse<java.util.List<AlertDTO>>> listAlerts(
            @RequestParam(name = "severity", required = false) AlertSeverity severity,
            @RequestParam(name = "status", required = false) AlertStatus status) {
        java.util.List<AlertDTO> results;
        if (severity != null) {
            results = alertService.getAlertsBySeverity(severity);
        } else if (status != null) {
            results = alertService.getAlertsByStatus(status);
        } else {
            results = alertService.getAllAlerts();
        }
        return ResponseEntity.ok(ApiResponse.ok(results, "Alerts fetched"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER','ADMIN')")
    public ResponseEntity<ApiResponse<AlertDTO>> getAlert(@PathVariable Long id) {
        AlertDTO dto = alertService.getAlertById(id);
        return ResponseEntity.ok(ApiResponse.ok(dto, "Alert fetched"));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER','ADMIN')")
    public ResponseEntity<ApiResponse<AlertDTO>> createAlert(@Valid @RequestBody CreateAlertRequest request) {
        AlertDTO created = alertService.createAlert(request.transactionId(), request.description());
        return ResponseEntity.ok(ApiResponse.ok(created, "Alert created"));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER','ADMIN')")
    public ResponseEntity<ApiResponse<AlertDTO>> updateStatus(@PathVariable Long id,
            @Valid @RequestBody UpdateAlertStatusRequest request) {
        AlertDTO updated = alertService.updateAlertStatus(id, request);
        return ResponseEntity.ok(ApiResponse.ok(updated, "Alert status updated"));
    }

    @GetMapping("/critical")
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER','ADMIN')")
    public ResponseEntity<ApiResponse<java.util.List<AlertDTO>>> getCriticalAlerts() {
        java.util.List<AlertDTO> critical = alertService.getAlertsBySeverity(AlertSeverity.CRITICAL);
        return ResponseEntity.ok(ApiResponse.ok(critical, "Critical alerts"));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('AUDITOR','ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Long>>> stats() {
        long active = alertService.countActiveAlerts();
        Map<String, Long> m = java.util.Map.of("activeAlerts", active);
        return ResponseEntity.ok(ApiResponse.ok(m, "Alert stats"));
    }
}
