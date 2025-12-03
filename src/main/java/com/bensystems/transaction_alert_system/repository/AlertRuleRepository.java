package com.bensystems.transaction_alert_system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bensystems.transaction_alert_system.model.AlertRule;

public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {
    Optional<AlertRule> findByRuleName(String ruleName);

    List<AlertRule> findByIsActiveTrue();

    List<AlertRule> findAllByOrderByPriorityAsc();

}
