package com.bensystems.transaction_alert_system.exception;

/**
 * Exception thrown when a requested resource is not found.
 * 
 * TODO:
 * - Extend RuntimeException
 * - Create constructor that accepts a message (e.g., "User with id 123 not
 * found")
 * - Create constructor that accepts message + Throwable cause
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
