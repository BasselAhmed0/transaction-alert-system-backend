package com.bensystems.transaction_alert_system.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.bensystems.transaction_alert_system.dto.AlertReport;
import com.bensystems.transaction_alert_system.dto.ReportSummary;
import com.bensystems.transaction_alert_system.dto.TransactionReport;
import com.bensystems.transaction_alert_system.enums.Role;

public interface ReportService {
    ReportSummary getSystemSummary();

    List<TransactionReport> getTransactionsReport(LocalDate start, LocalDate end);

    List<AlertReport> getAlertsReportBySeverity();

    Map<Role, Long> countUsersByRole();

}
