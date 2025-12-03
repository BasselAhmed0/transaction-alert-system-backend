package com.bensystems.transaction_alert_system.service.engine;

import com.bensystems.transaction_alert_system.model.Transaction;

/**
 * Risk scoring engine responsible for calculating risk scores for transactions
 * based on multiple factors like amount, frequency, patterns, and geography.
 * 
 * TODO - Methods to define in interface:
 * 
 * 1. calculateRiskScore(Transaction transaction)
 * - Purpose: Calculate overall risk score (0-100) for a transaction
 * - Return: int (risk score)
 * - Process: Sum all individual risk factors
 * 
 * 2. calculateAmountRiskFactor(BigDecimal amount)
 * - Purpose: Calculate risk based on transaction amount
 * - Return: int (0-60 points)
 * - Logic: Higher amounts = higher risk
 * < 1,000: 5 points
 * 1,000-5,000: 10 points
 * 5,000-10,000: 20 points
 * 10,000-50,000: 40 points
 * > 50,000: 60 points
 * 
 * 3. calculateFrequencyRiskFactor(String accountNumber)
 * - Purpose: Calculate risk based on transaction frequency
 * - Return: int (0-40 points)
 * - Logic: More transactions = higher risk
 * 1-2/day: 0 points
 * 3-5/day: 10 points
 * 6-10/day: 25 points
 * > 10/day: 40 points
 * 
 * 4. calculatePatternRiskFactor(Transaction transaction)
 * - Purpose: Calculate risk based on suspicious patterns
 * - Return: int (0-30 points)
 * - Logic: Round amounts, structuring patterns, unusual times
 * 
 * 5. calculateGeographicRiskFactor(String countryCode)
 * - Purpose: Calculate risk based on geographic location
 * - Return: int (0-20 points)
 * - Logic: High-risk countries, unusual locations for customer
 * 
 * 6. getRiskLevel(int riskScore)
 * - Purpose: Convert numeric score to risk level string
 * - Return: String ("LOW", "MEDIUM", "HIGH", "CRITICAL")
 * - Logic: 0-25: LOW
 * 26-50: MEDIUM
 * 51-75: HIGH
 * 76-100: CRITICAL
 */
import java.math.BigDecimal;

public interface RiskScoringEngine {

    int calculateRiskScore(Transaction transaction);

    int calculateAmountRiskFactor(BigDecimal amount);

    int calculateFrequencyRiskFactor(String accountNumber);

    int calculatePatternRiskFactor(Transaction transaction);

    int calculateGeographicRiskFactor(String countryCode);

    String getRiskLevel(int riskScore);
}
