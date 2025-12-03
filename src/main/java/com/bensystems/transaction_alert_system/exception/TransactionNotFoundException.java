package com.bensystems.transaction_alert_system.exception;

/**
 * Exception thrown when a requested transaction is not found.
 * HTTP Status: 404 Not Found
 */
public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(String message) {
        super(message);
    }

    public TransactionNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
