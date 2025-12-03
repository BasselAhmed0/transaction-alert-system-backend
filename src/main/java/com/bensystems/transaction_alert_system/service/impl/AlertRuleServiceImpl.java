package com.bensystems.transaction_alert_system.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;

import com.bensystems.transaction_alert_system.dto.AlertRuleResponse;
import com.bensystems.transaction_alert_system.dto.CreateAlertRuleRequest;
import com.bensystems.transaction_alert_system.dto.UpdateAlertRuleRequest;
import com.bensystems.transaction_alert_system.exception.AlertRuleNotFoundException;
import com.bensystems.transaction_alert_system.exception.BadRequestException;
import com.bensystems.transaction_alert_system.model.AlertRule;
import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.enums.RuleType;
import com.bensystems.transaction_alert_system.enums.RulePriority;
import com.bensystems.transaction_alert_system.repository.AlertRuleRepository;
import com.bensystems.transaction_alert_system.service.AlertRuleService;
import com.bensystems.transaction_alert_system.service.engine.AlertRuleEngine;

/**
 * Service implementation for alert rule management operations.
 * This skeleton contains method stubs with descriptive TODOs.
 * Each method must validate inputs, work with repositories, map to DTOs, and
 * return DTO responses.
 */
@Service
public class AlertRuleServiceImpl implements AlertRuleService {

    private final AlertRuleRepository alertRuleRepository;
    private final AlertRuleEngine alertRuleEngine;

    public AlertRuleServiceImpl(AlertRuleRepository alertRuleRepository, AlertRuleEngine alertRuleEngine) {
        this.alertRuleRepository = alertRuleRepository;
        this.alertRuleEngine = alertRuleEngine;
    }

    @Override
    public List<AlertRuleResponse> getAllRules() {
        return alertRuleRepository.findAll().stream()
                .map(r -> new AlertRuleResponse(r.getId(), r.getRuleName(), r.getDescription(),
                        r.getRuleType() != null ? r.getRuleType().name() : null,
                        r.getDefaultSeverity(), Boolean.TRUE.equals(r.getIsActive()), r.getThresholdAmount(),
                        r.getTimeWindowMinutes(), r.getTransactionCountThreshold(),
                        r.getPriority() != null ? r.getPriority().getLevel() : null,
                        r.getCreatedAt(), r.getUpdatedAt()))
                .toList();
    }

    @Override
    public AlertRuleResponse createRule(CreateAlertRuleRequest request) {
        // TODO: Validate request fields (name, description, threshold, condition not
        // null)
        // TODO: Check that rule name is unique; throw BadRequestException if duplicate
        // TODO: Map CreateAlertRuleRequest to AlertRule entity
        // TODO: Validate rule logic/expression syntax before saving
        // TODO: Save rule to repository
        // TODO: Refresh AlertRuleEngine rules cache if applicable
        // TODO: Map to AlertRuleResponse and return
        if (request == null || request.ruleName() == null || request.ruleName().isBlank())
            throw new BadRequestException("Invalid rule request");
        if (alertRuleRepository.findByRuleName(request.ruleName()).isPresent())
            throw new BadRequestException("Rule with name already exists");
        AlertRule r = new AlertRule();
        r.setRuleName(request.ruleName());
        r.setDescription(request.description());
        r.setDefaultSeverity(request.defaultSeverity());
        r.setIsActive(true); // default for create
        r.setThresholdAmount(request.thresholdAmount());
        r.setTimeWindowMinutes(request.timeWindowMinutes());
        r.setTransactionCountThreshold(request.transactionCountThreshold());
        // Convert ruleType string to enum safely
        if (request.ruleType() != null && !request.ruleType().isBlank()) {
            var rt = parseRuleType(request.ruleType());
            r.setRuleType(rt);
        }
        // Convert priority level integer to RulePriority enum
        if (request.priority() != null) {
            var rp = parsePriority(request.priority());
            r.setPriority(rp);
        }
        AlertRule saved = alertRuleRepository.save(r);
        // Refresh rules in engine if necessary
        // alertRuleEngine.reloadRules(); // optional
        return new AlertRuleResponse(saved.getId(), saved.getRuleName(), saved.getDescription(),
                saved.getRuleType() != null ? saved.getRuleType().name() : null, saved.getDefaultSeverity(),
                Boolean.TRUE.equals(saved.getIsActive()), saved.getThresholdAmount(), saved.getTimeWindowMinutes(),
                saved.getTransactionCountThreshold(),
                saved.getPriority() != null ? saved.getPriority().getLevel() : null,
                saved.getCreatedAt(), saved.getUpdatedAt());
    }

    @Override
    public AlertRuleResponse updateRule(Long id, UpdateAlertRuleRequest request) {
        // TODO: Validate id is not null/negative
        // TODO: Fetch rule by id; throw AlertRuleNotFoundException if missing
        // TODO: Validate request fields
        // TODO: Apply permitted updates (name, description, threshold, etc.)
        // TODO: If logic/expression is being updated, validate syntax
        // TODO: Save to repository
        // TODO: Refresh AlertRuleEngine rules cache
        // TODO: Map to AlertRuleResponse and return
        AlertRule r = alertRuleRepository.findById(id)
                .orElseThrow(() -> new AlertRuleNotFoundException("Rule not found: " + id));
        // Update rule name is not supported via UpdateAlertRuleRequest (no field)
        if (request.description() != null)
            r.setDescription(request.description());
        if (request.defaultSeverity() != null)
            r.setDefaultSeverity(request.defaultSeverity());
        // Update isActive (primitive boolean in DTO, always provided)
        r.setIsActive(request.isActive());
        if (request.thresholdAmount() != null)
            r.setThresholdAmount(request.thresholdAmount());
        if (request.timeWindowMinutes() != null)
            r.setTimeWindowMinutes(request.timeWindowMinutes());
        if (request.transactionCountThreshold() != null)
            r.setTransactionCountThreshold(request.transactionCountThreshold());
        // Update ruleType not part of UpdateAlertRuleRequest; skip unless DTO adds it.
        AlertRule saved = alertRuleRepository.save(r);
        // alertRuleEngine.reloadRules(); // optional
        return new AlertRuleResponse(saved.getId(), saved.getRuleName(), saved.getDescription(),
                saved.getRuleType() != null ? saved.getRuleType().name() : null, saved.getDefaultSeverity(),
                Boolean.TRUE.equals(saved.getIsActive()), saved.getThresholdAmount(), saved.getTimeWindowMinutes(),
                saved.getTransactionCountThreshold(),
                saved.getPriority() != null ? saved.getPriority().getLevel() : null,
                saved.getCreatedAt(), saved.getUpdatedAt());
    }

    @Override
    public boolean deleteRule(Long id) {
        // TODO: Validate id is not null/negative
        // TODO: Fetch rule by id; throw AlertRuleNotFoundException if missing
        // TODO: Implement soft-delete (set isActive = false) or hard-delete per
        // requirements
        // TODO: Refresh AlertRuleEngine rules cache
        // TODO: Return true on success
        AlertRule r = alertRuleRepository.findById(id)
                .orElseThrow(() -> new AlertRuleNotFoundException("Rule not found: " + id));
        // Soft-delete
        r.setIsActive(false);
        alertRuleRepository.save(r);
        // alertRuleEngine.reloadRules(); // optional
        return true;
    }

    @Override
    public List<AlertRuleResponse> getActiveRules() {
        // TODO: Query repository for rules with isActive = true
        // TODO: Map all results to AlertRuleResponses and return as list
        List<AlertRule> active = alertRuleRepository.findByIsActiveTrue();
        return active.stream().map(saved -> new AlertRuleResponse(saved.getId(), saved.getRuleName(),
                saved.getDescription(), saved.getRuleType() != null ? saved.getRuleType().name() : null,
                saved.getDefaultSeverity(), Boolean.TRUE.equals(saved.getIsActive()), saved.getThresholdAmount(),
                saved.getTimeWindowMinutes(), saved.getTransactionCountThreshold(),
                saved.getPriority() != null ? saved.getPriority().getLevel() : null, saved.getCreatedAt(),
                saved.getUpdatedAt())).toList();
    }

    @Override
    public boolean evaluateTransaction(Transaction transaction) {
        // TODO: Validate transaction is not null
        // TODO: Delegate to AlertRuleEngine.evaluate(transaction) to check all active
        // rules
        // TODO: Return true if transaction is risky per any rule, false otherwise
        if (transaction == null)
            return false;
        return alertRuleEngine.evaluateTransaction(transaction);
    }

    // === Helper Converters ===
    private RuleType parseRuleType(String s) {
        if (s == null || s.isBlank())
            return null;
        try {
            return RuleType.valueOf(s.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid rule type: " + s);
        }
    }

    private RulePriority parsePriority(Integer level) {
        if (level == null)
            return RulePriority.DEFAULT;
        for (var p : RulePriority.values()) {
            if (p.getLevel() == level)
                return p;
        }
        throw new BadRequestException("Invalid priority level: " + level);
    }
}
