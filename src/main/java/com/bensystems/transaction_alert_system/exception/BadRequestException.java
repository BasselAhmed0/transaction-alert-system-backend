package com.bensystems.transaction_alert_system.exception;

/**
 * Exception thrown when a request contains invalid data or parameters.
 * HTTP Status: 400 Bad Request
 * 
 * TODO:
 * - Extend RuntimeException
 * - Create constructor that accepts a message (e.g., "Amount must be greater
 * than 0")
 * - Create constructor that accepts message + Throwable cause
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
