package com.bensystems.transaction_alert_system.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.EnumMap;
import com.bensystems.transaction_alert_system.repository.UserRepository;
import com.bensystems.transaction_alert_system.repository.TransactionRepository;
import com.bensystems.transaction_alert_system.repository.AlertRepository;
import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.model.Alert;

import com.bensystems.transaction_alert_system.dto.AlertReport;
import com.bensystems.transaction_alert_system.dto.ReportSummary;
import com.bensystems.transaction_alert_system.dto.TransactionReport;
import com.bensystems.transaction_alert_system.enums.Role;
import com.bensystems.transaction_alert_system.service.ReportService;

@Service
public class ReportServiceImpl implements ReportService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final AlertRepository alertRepository;

    public ReportServiceImpl(UserRepository userRepository, TransactionRepository transactionRepository,
            AlertRepository alertRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
    }

    @Override
    public ReportSummary getSystemSummary() {
        long totalUsers = userRepository.count();
        long totalTransactions = transactionRepository.count();
        long totalAlerts = alertRepository.count();
        long flaggedTransactions = transactionRepository.findByIsFlaggedTrue().size();
        BigDecimal totalVolume = transactionRepository.findAll().stream()
                .map(Transaction::getAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ReportSummary(totalUsers, totalTransactions, totalAlerts, flaggedTransactions, totalVolume);
    }

    @Override
    public List<TransactionReport> getTransactionsReport(LocalDate start, LocalDate end) {
        List<Transaction> all = transactionRepository.findAll();
        return all.stream()
                .filter(t -> (start == null || !t.getTransactionDate().toLocalDate().isBefore(start))
                        && (end == null || !t.getTransactionDate().toLocalDate().isAfter(end)))
                .map(t -> new TransactionReport(t.getId(),
                        t.getCreatedBy() != null ? t.getCreatedBy().getUsername() : null,
                        t.getAmount(), t.getTransactionType(), t.getStatus(), t.getTransactionDate().toLocalDate()))
                .toList();
    }

    @Override
    public List<AlertReport> getAlertsReportBySeverity() {
        List<Alert> all = alertRepository.findAll();
        return all.stream()
                .map(a -> new AlertReport(a.getId(), a.getAssignedTo() != null ? a.getAssignedTo().getUsername() : null,
                        a.getSeverity(), a.getStatus(), a.getCreatedAt()))
                .toList();
    }

    @Override
    public Map<Role, Long> countUsersByRole() {
        EnumMap<Role, Long> counts = new EnumMap<>(Role.class);
        for (Role r : Role.values()) {
            counts.put(r, (long) userRepository.findByRole(r).size());
        }
        return counts;
    }
}
