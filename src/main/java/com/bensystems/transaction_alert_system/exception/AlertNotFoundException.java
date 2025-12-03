package com.bensystems.transaction_alert_system.exception;

/**
 * Exception thrown when a requested alert is not found.
 * HTTP Status: 404 Not Found
 */
public class AlertNotFoundException extends RuntimeException {
    public AlertNotFoundException(String message) {
        super(message);
    }

    public AlertNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
