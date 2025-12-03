package com.bensystems.transaction_alert_system.exception;

/**
 * Exception thrown when trying to create a user that already exists.
 * HTTP Status: 409 Conflict
 * 
 * TODO:
 * - Extend RuntimeException
 * - Create constructor that accepts a message (e.g., "Username 'john_doe'
 * already exists")
 * - Create constructor that accepts message + Throwable cause
 */
public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }

    public UserAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);

    }
}
