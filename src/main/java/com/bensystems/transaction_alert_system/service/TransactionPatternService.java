package com.bensystems.transaction_alert_system.service;

import java.util.List;

import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.model.TransactionPattern;

public interface TransactionPatternService {
    TransactionPattern detectPatternForUser(Long userId);

    boolean isAnomalous(Transaction t);

    List<TransactionPattern> getAllPatterns();

    void updatePatterns();

}
