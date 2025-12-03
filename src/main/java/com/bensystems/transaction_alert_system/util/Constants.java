package com.bensystems.transaction_alert_system.util;

/**
 * Application-wide constants used throughout the system.
 * Centralize magic strings and numbers to avoid duplication.
 * 
 * TODO - Constants to define:
 * 
 * JWT/Security:
 * - JWT_SECRET = "your-secret-key-min-32-chars"
 * - JWT_EXPIRATION_MS = 86400000 (24 hours in milliseconds)
 * - REFRESH_TOKEN_EXPIRATION_MS = 604800000 (7 days)
 * - BCRYPT_STRENGTH = 10
 * 
 * Alert Rules:
 * - HIGH_VALUE_THRESHOLD = 10000.00 (BigDecimal)
 * - STRUCTURING_THRESHOLD = 9999.00
 * - RAPID_TRANSACTION_WINDOW_MINUTES = 60
 * - RAPID_TRANSACTION_COUNT_LIMIT = 5
 * - DORMANT_ACCOUNT_DAYS = 30
 * - VELOCITY_CHECK_AMOUNT = 50000.00
 * - VELOCITY_CHECK_WINDOW_HOURS = 24
 * 
 * Pagination:
 * - DEFAULT_PAGE_SIZE = 20
 * - MAX_PAGE_SIZE = 100
 * - DEFAULT_PAGE_NUMBER = 0
 * 
 * Error Messages:
 * - USER_NOT_FOUND = "User not found with id: %d"
 * - TRANSACTION_NOT_FOUND = "Transaction not found with id: %d"
 * - ALERT_NOT_FOUND = "Alert not found with id: %d"
 * - INVALID_CREDENTIALS = "Invalid username or password"
 * - USER_ALREADY_EXISTS = "User with username '%s' already exists"
 * - ACCOUNT_LOCKED = "Account is locked due to too many failed login attempts"
 * 
 * Success Messages:
 * - USER_CREATED = "User created successfully"
 * - TRANSACTION_CREATED = "Transaction created successfully"
 * - ALERT_RESOLVED = "Alert resolved successfully"
 * 
 * Roles (should match Role enum):
 * - ROLE_ADMIN = "ADMIN"
 * - ROLE_COMPLIANCE_OFFICER = "COMPLIANCE_OFFICER"
 * - ROLE_AUDITOR = "AUDITOR"
 * - ROLE_USER = "USER"
 * 
 * Alert Types:
 * - ALERT_HIGH_VALUE = "HIGH_VALUE"
 * - ALERT_RAPID_TRANSACTION = "RAPID_CONSECUTIVE_TRANSACTIONS"
 * - ALERT_STRUCTURING = "STRUCTURING"
 * - ALERT_DORMANT_ACCOUNT = "DORMANT_ACCOUNT_ACTIVITY"
 * - ALERT_GEOGRAPHIC_ANOMALY = "GEOGRAPHIC_ANOMALY"
 * - ALERT_VELOCITY = "HIGH_VELOCITY"
 * - ALERT_ROUND_AMOUNT = "ROUND_AMOUNT_PATTERN"
 */
public class Constants {

    // TODO: Add constant definitions here

    // Private constructor to prevent instantiation
    private Constants() {
        throw new AssertionError("Constants class should not be instantiated");
    }
}
