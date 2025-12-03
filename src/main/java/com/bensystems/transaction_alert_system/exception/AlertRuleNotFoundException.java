package com.bensystems.transaction_alert_system.exception;

/**
 * Exception thrown when a requested alert rule is not found.
 * HTTP Status: 404 Not Found
 */
public class AlertRuleNotFoundException extends RuntimeException {
    public AlertRuleNotFoundException(String message) {
        super(message);
    }

    public AlertRuleNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
