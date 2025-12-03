package com.bensystems.transaction_alert_system.exception;

/**
 * Exception thrown when user is authenticated but doesn't have permission.
 * HTTP Status: 403 Forbidden
 * 
 * TODO:
 * - Extend RuntimeException
 * - Create constructor that accepts a message (e.g., "You don't have permission
 * to access this resource")
 * - Create constructor that accepts message + Throwable cause
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }

    public ForbiddenException(String message, Throwable cause) {
        super(message, cause);
    }
}
