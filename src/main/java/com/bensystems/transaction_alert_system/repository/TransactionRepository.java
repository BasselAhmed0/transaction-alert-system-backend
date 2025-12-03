package com.bensystems.transaction_alert_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.enums.TransactionStatus;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByStatus(TransactionStatus status);

    List<Transaction> findByIsFlaggedTrue();

    List<Transaction> findByCreatedById(Long userId);

    // Query recent transactions for an account within a time window
    List<Transaction> findBySenderAccountAndTransactionDateBetween(String senderAccount, java.time.LocalDateTime start,
            java.time.LocalDateTime end);

    List<Transaction> findBySenderAccountAndTransactionDateAfter(String senderAccount, java.time.LocalDateTime after);

    List<Transaction> findBySenderAccountOrderByTransactionDateDesc(String senderAccount);

    @Query("SELECT t FROM Transaction t " +
            "WHERE LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "   OR LOWER(t.transactionType) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Transaction> search(@Param("keyword") String keyword);

}
