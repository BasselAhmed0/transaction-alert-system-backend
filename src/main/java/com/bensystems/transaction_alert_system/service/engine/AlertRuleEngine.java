package com.bensystems.transaction_alert_system.service.engine;

/**
 * Core alert rule engine responsible for evaluating transactions against alert
 * rules
 * and determining if an alert should be generated.
 * 
 * TODO - Methods to define in interface:
 * 
 * 1. evaluateTransaction(Transaction transaction)
 * - Purpose: Check transaction against all active alert rules
 * - Return: boolean (true if alert should be created)
 * 
 * 2. shouldTriggerHighValueAlert(Transaction transaction)
 * - Purpose: Check if transaction amount exceeds high-value threshold ($10,000)
 * - Return: boolean
 * - Logic: amount > threshold → trigger alert
 * 
 * 3. shouldTriggerRapidTransactionAlert(String accountNumber)
 * - Purpose: Check if account has too many transactions in short time window
 * - Return: boolean
 * - Logic: Count transactions in last 1 hour, if > 5 → trigger alert
 * 
 * 4. shouldTriggerStructuringAlert(Transaction transaction)
 * - Purpose: Check if transaction is just below reporting threshold ($9,999)
 * - Return: boolean
 * - Logic: amount close to $9,999 or $4,999 thresholds → trigger alert
 * 
 * 5. shouldTriggerDormantAccountAlert(String accountNumber)
 * - Purpose: Check if inactive account suddenly makes large transaction
 * - Return: boolean
 * - Logic: No transactions in 30 days + now large transaction → trigger alert
 * 
 * 6. shouldTriggerGeographicAlert(String countryCode)
 * - Purpose: Check if transaction from unusual location
 * - Return: boolean
 * - Logic: Country not in customer's normal countries → trigger alert
 * 
 * 7. shouldTriggerVelocityAlert(String accountNumber)
 * - Purpose: Check if total transactions in 24h exceeds limit ($50,000)
 * - Return: boolean
 * - Logic: Sum last 24h transactions > $50,000 → trigger alert
 * 
 * 8. getAlertDescription(String alertType)
 * - Purpose: Get human-readable description for alert type
 * - Return: String
 */
public interface AlertRuleEngine {

    /**
     * Evaluate a single transaction against configured alert rules.
     *
     * @param transaction the transaction to evaluate
     * @return true if an alert should be generated for this transaction
     */
    boolean evaluateTransaction(com.bensystems.transaction_alert_system.model.Transaction transaction);

    boolean shouldTriggerHighValueAlert(com.bensystems.transaction_alert_system.model.Transaction transaction);

    boolean shouldTriggerRapidTransactionAlert(String accountNumber);

    boolean shouldTriggerStructuringAlert(com.bensystems.transaction_alert_system.model.Transaction transaction);

    boolean shouldTriggerDormantAccountAlert(String accountNumber,
            com.bensystems.transaction_alert_system.model.Transaction transaction);

    boolean shouldTriggerGeographicAlert(String countryCode);

    boolean shouldTriggerVelocityAlert(String accountNumber);

    /**
     * Human readable description for an alert type key
     */
    String getAlertDescription(String alertType);
}
