package com.bensystems.transaction_alert_system.service.engine;

import com.bensystems.transaction_alert_system.model.Transaction;

/**
 * Pattern detection engine responsible for identifying suspicious transaction
 * patterns
 * like structuring (smurfing), round amounts, rapid transactions, and dormant
 * account activity.
 * 
 * TODO - Methods to define in interface:
 * 
 * 1. detectPatterns(String accountNumber)
 * - Purpose: Scan account for all suspicious patterns
 * - Return: List<String> (list of detected patterns)
 * 
 * 2. isStructuringPattern(Transaction transaction)
 * - Purpose: Detect structuring - multiple transactions just below threshold
 * - Return: boolean
 * - Logic: Amount close to $9,999 or $4,999 limits
 * 
 * 3. isRoundAmountPattern(Transaction transaction)
 * - Purpose: Detect if amount is suspicious round number
 * - Return: boolean
 * - Logic: $10,000, $50,000, $5,000 exact amounts
 * 
 * 4. isRapidSequencePattern(String accountNumber)
 * - Purpose: Detect rapid successive transactions
 * - Return: boolean
 * - Logic: Multiple transactions within 1 hour from same account
 * 
 * 5. isDormantAccountActivity(String accountNumber, Transaction transaction)
 * - Purpose: Detect sudden activity from previously inactive account
 * - Return: boolean
 * - Logic: No activity 30+ days, then large transaction
 * 
 * 6. recordPattern(String accountNumber, String patternType, String details)
 * - Purpose: Store detected pattern in TransactionPattern table
 * - Return: void
 * - Updates: PatternOccurrenceCount, lastDetected timestamp
 * 
 * 7. getPatternRiskScore(String patternType)
 * - Purpose: Get risk score for specific pattern type
 * - Return: int
 */
import java.util.List;

public interface PatternDetectionEngine {

    List<String> detectPatterns(String accountNumber);

    boolean isStructuringPattern(Transaction transaction);

    boolean isRoundAmountPattern(Transaction transaction);

    boolean isRapidSequencePattern(String accountNumber);

    boolean isDormantAccountActivity(String accountNumber, Transaction transaction);

    void recordPattern(String accountNumber, String patternType, String details);

    int getPatternRiskScore(String patternType);
}
