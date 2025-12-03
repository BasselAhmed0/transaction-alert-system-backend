package com.bensystems.transaction_alert_system.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.model.TransactionPattern;
import com.bensystems.transaction_alert_system.repository.TransactionPatternRepository;
import com.bensystems.transaction_alert_system.service.TransactionPatternService;

@Service
public class TransactionPatternServiceImpl implements TransactionPatternService {

    private final TransactionPatternRepository transactionPatternRepository;

    public TransactionPatternServiceImpl(TransactionPatternRepository transactionPatternRepository) {
        this.transactionPatternRepository = transactionPatternRepository;
    }

    @Override
    public TransactionPattern detectPatternForUser(Long userId) {
        // Basic placeholder: no real detection algorithm implemented yet. Return null.
        return null;
    }

    @Override
    public boolean isAnomalous(Transaction t) {
        if (t == null)
            return false;
        // Simple heuristic: very high amount and flagged
        return Boolean.TRUE.equals(t.getIsFlagged()) || (t.getAmount() != null && t.getAmount().doubleValue() > 100000);
    }

    @Override
    public List<TransactionPattern> getAllPatterns() {
        return transactionPatternRepository.findAll();
    }

    @Override
    public void updatePatterns() {
        // Placeholder: this would run periodic detection and update/insert pattern
        // records
        // For now, no-op.
    }
}
