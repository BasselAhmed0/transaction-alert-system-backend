package com.bensystems.transaction_alert_system.exception;

/**
 * Exception thrown when login credentials are invalid.
 * HTTP Status: 401 Unauthorized
 * 
 * TODO:
 * - Extend RuntimeException
 * - Create constructor that accepts a message (e.g., "Invalid username or
 * password")
 * - Create constructor that accepts message + Throwable cause
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }

    public InvalidCredentialsException(String message, Throwable cause) {
        super(message, cause);
    }
}
