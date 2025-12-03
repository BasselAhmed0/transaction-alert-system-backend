package com.bensystems.transaction_alert_system.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bensystems.transaction_alert_system.dto.ApiResponse;
import com.bensystems.transaction_alert_system.dto.ReportSummary;
import com.bensystems.transaction_alert_system.service.AlertService;
import com.bensystems.transaction_alert_system.service.ReportService;

/**
 * Report generation endpoints for analytics, statistics, and exports.
 *
 * This controller is a small, working placeholder with beginner guidance.
 * Implement real report logic in `ReportService` and keep controllers thin.
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private static final Logger log = LoggerFactory.getLogger(ReportController.class);

    private final ReportService reportService;
    private final AlertService alertService;

    public ReportController(ReportService reportService, AlertService alertService) {
        this.reportService = reportService;
        this.alertService = alertService;
    }

    /**
     * Placeholder dashboard endpoint. Replace the body with a call to
     * `reportService.getDashboardStats(dateFrom, dateTo)` and map results
     * to a DTO for returning inside `ApiResponse.ok(...)`.
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER','AUDITOR','ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard(
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        log.debug("Dashboard request dateFrom={} dateTo={}", dateFrom, dateTo);
        ReportSummary summary = reportService.getSystemSummary();
        long criticalAlerts = alertService
                .getAlertsBySeverity(com.bensystems.transaction_alert_system.enums.AlertSeverity.CRITICAL).size();
        Map<String, Object> payload = Map.of("summary", summary, "criticalAlerts", criticalAlerts);
        return ResponseEntity.ok(ApiResponse.ok(payload, "Dashboard summary"));
    }

    /**
     * Example export endpoint (returns empty body for now).
     * Replace implementation with a call to a ReportService export method
     * that returns bytes for the requested format.
     */
    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER','ADMIN')")
    public ResponseEntity<byte[]> exportReport(@RequestParam(defaultValue = "pdf") String format) {
        log.debug("Export request format={}", format);
        byte[] payload = new byte[0]; // placeholder; replace with reportService.generateExport(...)
        String filename = "report." + ("excel".equalsIgnoreCase(format) ? "xlsx" : "pdf");
        MediaType contentType = "excel".equalsIgnoreCase(format)
                ? MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                : MediaType.APPLICATION_PDF;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(contentType)
                .body(payload);
    }

}