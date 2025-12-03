package com.bensystems.transaction_alert_system.dto;

import java.time.LocalDateTime;

import com.bensystems.transaction_alert_system.enums.Role;

/**
 * User response DTO for public user information exposure.
 * Used in registration, profile, and user management endpoints.
 * Excludes sensitive fields like password hash and should never expose them.
 */
public record UserResponse(
                Long id,
                String username,
                String email,
                String fullName,
                Role role,
                boolean isActive,
                boolean isAccountLocked,
                int failedLoginAttempts,
                LocalDateTime createdAt,
                LocalDateTime updatedAt) {
}
