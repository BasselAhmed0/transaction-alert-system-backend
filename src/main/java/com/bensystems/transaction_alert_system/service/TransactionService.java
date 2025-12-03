package com.bensystems.transaction_alert_system.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.bensystems.transaction_alert_system.dto.CreateTransactionRequest;
import com.bensystems.transaction_alert_system.dto.TransactionDTO;
import com.bensystems.transaction_alert_system.dto.UpdateTransactionRequest;
import com.bensystems.transaction_alert_system.enums.TransactionStatus;
import com.bensystems.transaction_alert_system.enums.TransactionType;

/**
 * Service interface for transaction operations.
 * All methods return DTOs, never entities.
 */
public interface TransactionService {

    List<TransactionDTO> getAllTransactions();

    // CRUD Operations
    TransactionDTO createTransaction(CreateTransactionRequest request);

    TransactionDTO getTransactionById(Long id);

    Page<TransactionDTO> getAllTransactions(Pageable pageable);

    TransactionDTO updateTransaction(Long id, UpdateTransactionRequest request);

    boolean deleteTransaction(Long id);

    // Search & Filter Operations
    List<TransactionDTO> getTransactionsByStatus(TransactionStatus status);

    List<TransactionDTO> getTransactionsByType(TransactionType type);

    List<TransactionDTO> getFlaggedTransactions();

    List<TransactionDTO> searchTransactions(String keyword);
}
