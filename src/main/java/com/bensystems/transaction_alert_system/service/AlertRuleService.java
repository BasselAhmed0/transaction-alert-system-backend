package com.bensystems.transaction_alert_system.service;

import java.util.List;

import com.bensystems.transaction_alert_system.dto.AlertRuleResponse;
import com.bensystems.transaction_alert_system.dto.CreateAlertRuleRequest;
import com.bensystems.transaction_alert_system.dto.UpdateAlertRuleRequest;
import com.bensystems.transaction_alert_system.model.Transaction;

/**
 * Service interface for alert rule management operations.
 * All methods return DTOs, never entities.
 */
public interface AlertRuleService {

    List<AlertRuleResponse> getAllRules();

    AlertRuleResponse createRule(CreateAlertRuleRequest request);

    AlertRuleResponse updateRule(Long id, UpdateAlertRuleRequest request);

    boolean deleteRule(Long id);

    List<AlertRuleResponse> getActiveRules();

    boolean evaluateTransaction(Transaction transaction);
}
