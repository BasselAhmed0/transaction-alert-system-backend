package com.bensystems.transaction_alert_system.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "transaction_patterns", indexes = {
        @Index(name = "idx_pattern_account", columnList = "account_number"),
        @Index(name = "idx_pattern_type", columnList = "pattern_type")
})
public class TransactionPattern {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "transaction_pattern_seq")
    @SequenceGenerator(name = "transaction_pattern_seq", sequenceName = "transaction_pattern_seq", allocationSize = 1)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "account_number", nullable = false, length = 50)
    private String accountNumber;

    @Column(name = "pattern_type", nullable = false, length = 50)
    private String patternType;

    @Column(name = "occurrence_count", nullable = false)
    private Integer occurrenceCount = 1;

    @Column(name = "first_detected")
    private LocalDateTime firstDetected;
    @Column(name = "last_detected")
    private LocalDateTime lastDetected;

    @Column(name = "pattern_data", columnDefinition = "TEXT")
    private String patternData;

    @Column(name = "risk_level", nullable = false)
    private Integer riskLevel;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
