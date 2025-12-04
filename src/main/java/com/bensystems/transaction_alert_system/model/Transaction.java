package com.bensystems.transaction_alert_system.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bensystems.transaction_alert_system.enums.TransactionStatus;
import com.bensystems.transaction_alert_system.enums.TransactionType;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "transaction_seq")
    @SequenceGenerator(name = "transaction_seq", sequenceName = "transaction_seq", allocationSize = 1)
    @EqualsAndHashCode.Include
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "sender_account", length = 50, nullable = false)
    private String senderAccount;

    @Column(name = "receiver_account", length = 50, nullable = false)
    private String receiverAccount;

    @Column(name = "sender_name", length = 100, nullable = false)
    private String senderName;

    @Column(name = "receiver_name", length = 100, nullable = false)
    private String receiverName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;

    @Column(name = "risk_score", nullable = false)
    private Integer riskScore = 0;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Column(length = 3, nullable = false)
    private String currency = "USD";

    @Column(name = "reference_number", length = 50)
    private String referenceNumber;

    @Column(name = "country_code", length = 3)
    private String countryCode;

    @Column(name = "is_flagged", nullable = false)
    private Boolean isFlagged = false;

    // === Relationships ===
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
