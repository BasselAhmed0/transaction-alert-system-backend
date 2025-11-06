package com.bensystems.transaction_alert_system.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bensystems.transaction_alert_system.enums.AlertSeverity;
import com.bensystems.transaction_alert_system.enums.RulePriority;
import com.bensystems.transaction_alert_system.enums.RuleType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AlertRule {

    @GeneratedValue(generator = "alert_rules_seq", strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = "alert_rules_seq", sequenceName = "alert_rules_seq")
    @Id
    @EqualsAndHashCode.Include
    private Long id;

    @Column(length = 100, unique = true, nullable = false)
    private String ruleName;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    private AlertSeverity defaulSeverity;

    private Boolean isActive = true;

    @Column(precision = 15, scale = 2)
    private BigDecimal thresholdAmount;

    private Integer timeWindowMinutes;
    private Integer transactionCountThreshold;

    @Enumerated(EnumType.STRING)
    private RuleType rulesType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private RulePriority priority = RulePriority.HIGH;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
// AlertRule │
// ├─────────────────────────────────────────────┤
// │ PK: id BIGINT │
// │ rule_name VARCHAR(100) UNIQUE NOT NULL │
// │ description TEXT NOT NULL │
// │ default_severity ENUM NOT NULL │
// │ is_active BOOLEAN DEFAULT TRUE │
// │ threshold_amount DECIMAL(15,2) │
// │ time_window_minutes INT │
// │ transaction_count_threshold INT │
// │ rule_type VARCHAR(50) │
// │ priority INT DEFAULT 1 │
// │ created_at TIMESTAMP NOT NULL │
// │ updated_at TIMESTAMP