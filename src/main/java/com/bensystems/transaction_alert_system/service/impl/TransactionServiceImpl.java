package com.bensystems.transaction_alert_system.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.modelmapper.ModelMapper;
import com.bensystems.transaction_alert_system.service.TransactionService;
import com.bensystems.transaction_alert_system.service.engine.AlertRuleEngine;
import com.bensystems.transaction_alert_system.service.engine.RiskScoringEngine;
import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.dto.CreateTransactionRequest;
import com.bensystems.transaction_alert_system.dto.TransactionDTO;
import com.bensystems.transaction_alert_system.dto.UpdateTransactionRequest;
import com.bensystems.transaction_alert_system.enums.TransactionStatus;
import com.bensystems.transaction_alert_system.enums.TransactionType;
import com.bensystems.transaction_alert_system.exception.TransactionNotFoundException;
import com.bensystems.transaction_alert_system.repository.TransactionRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final ModelMapper modelMapper;
    private final AlertRuleEngine alertRuleEngine;
    private final RiskScoringEngine riskScoringEngine;
    private static final String NOT_FOUND_PREFIX = "Transaction with id ";
    private static final String NOT_FOUND_SUFFIX = " not found";

    public TransactionServiceImpl(TransactionRepository transactionRepository, ModelMapper modelMapper,
            AlertRuleEngine alertRuleEngine, RiskScoringEngine riskScoringEngine) {
        this.transactionRepository = transactionRepository;
        this.modelMapper = modelMapper;
        this.alertRuleEngine = alertRuleEngine;
        this.riskScoringEngine = riskScoringEngine;
    }

    @Override
    public TransactionDTO createTransaction(CreateTransactionRequest request) {

        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero.");
        }

        Transaction transaction = modelMapper.map(request, Transaction.class);
        if (transaction.getTransactionDate() == null) {
            transaction.setTransactionDate(java.time.LocalDateTime.now());
        }

        // Evaluate rules and calculate risk
        alertRuleEngine.evaluateTransaction(transaction);
        int score = riskScoringEngine.calculateRiskScore(transaction);
        transaction.setRiskScore(score);
        transactionRepository.save(transaction);

        return modelMapper.map(transaction, TransactionDTO.class);
    }

    @Override
    public TransactionDTO getTransactionById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid transaction ID.");
        }
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(NOT_FOUND_PREFIX + id + NOT_FOUND_SUFFIX));
        return modelMapper.map(transaction, TransactionDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getAllTransactions() {
        // Avoid loading unlimited rows into memory for unpaged calls.
        // Use a sensible default cap for unpaged retrievals and a default sort.
        final int MAX_UNPAGED_RESULTS = 1000;
        PageRequest pr = PageRequest.of(0, MAX_UNPAGED_RESULTS, Sort.by(Sort.Direction.DESC, "transactionDate"));
        Page<Transaction> page = transactionRepository.findAll(pr);
        return page.getContent().stream()
                .map(t -> modelMapper.map(t, TransactionDTO.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionDTO> getAllTransactions(Pageable pageable) {
        // Protect against abusive page sizes and provide a default sort if none
        // provided.
        final int MAX_PAGE_SIZE = 500;
        int size = Math.clamp(pageable.getPageSize(), 1, MAX_PAGE_SIZE);
        Sort sort = pageable.getSort().isSorted() ? pageable.getSort()
                : Sort.by(Sort.Direction.DESC, "transactionDate");
        PageRequest pr = PageRequest.of(Math.max(0, pageable.getPageNumber()), size, sort);
        Page<Transaction> page = transactionRepository.findAll(pr);
        return page.map(tx -> modelMapper.map(tx, TransactionDTO.class));
    }

    @Override
    public TransactionDTO updateTransaction(Long id, UpdateTransactionRequest request) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid transaction ID.");
        }
        Objects.requireNonNull(request, "Update request must not be null");

        Transaction existing = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(NOT_FOUND_PREFIX + id + NOT_FOUND_SUFFIX));

        boolean dirty = false;

        if (request.status() != null && request.status() != existing.getStatus()) {
            existing.setStatus(request.status());
            dirty = true;
        }

        if (request.description() != null && !request.description().equals(existing.getDescription())) {
            existing.setDescription(request.description());
            dirty = true;
        }

        if (dirty) {
            // Re-evaluate risk and alerts after permitted updates
            int newScore = riskScoringEngine.calculateRiskScore(existing);
            existing.setRiskScore(newScore);
            alertRuleEngine.evaluateTransaction(existing);
            transactionRepository.save(existing);
        }

        return modelMapper.map(existing, TransactionDTO.class);
    }

    @Override
    public boolean deleteTransaction(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid transaction ID.");
        }
        Transaction existing = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(NOT_FOUND_PREFIX + id + NOT_FOUND_SUFFIX));

        // Perform a soft-delete by marking status CANCELLED so history is retained.
        existing.setStatus(com.bensystems.transaction_alert_system.enums.TransactionStatus.CANCELLED);
        transactionRepository.save(existing);
        return true;
    }

    @Override
    public List<TransactionDTO> getTransactionsByStatus(TransactionStatus status) {
        Objects.requireNonNull(status, "status must not be null");
        List<Transaction> transactions = transactionRepository.findByStatus(status);
        return transactions.stream().map(t -> modelMapper.map(t, TransactionDTO.class)).toList();
    }

    @Override
    public List<TransactionDTO> getTransactionsByType(TransactionType type) {
        Objects.requireNonNull(type, "type must not be null");
        // Repository method for transaction type isn't present; filter in memory.
        List<Transaction> transactions = transactionRepository.findAll();
        return transactions.stream()
                .filter(t -> t.getTransactionType() == type)
                .map(t -> modelMapper.map(t, TransactionDTO.class))
                .toList();
    }

    @Override
    public List<TransactionDTO> getFlaggedTransactions() {
        List<Transaction> flagged = transactionRepository.findByIsFlaggedTrue();
        return flagged.stream().map(t -> modelMapper.map(t, TransactionDTO.class)).toList();
    }

    @Override
    public List<TransactionDTO> searchTransactions(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        List<Transaction> results = transactionRepository.search(keyword);
        return results.stream().map(t -> modelMapper.map(t, TransactionDTO.class)).toList();
    }
}