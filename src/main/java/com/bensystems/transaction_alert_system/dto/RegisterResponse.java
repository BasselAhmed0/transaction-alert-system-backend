package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.Role;

/**
 * Response DTO for user registration endpoint.
 */
public record RegisterResponse(
        Long userId,
        String username,
        String email,
        String fullName,
        Role role,
        Boolean isActive,
        String message) {

    /**
     * Factory method for successful registration.
     */
    public static RegisterResponse success(Long userId, String username, String email, String fullName, Role role) {
        return new RegisterResponse(userId, username, email, fullName, role, true, "User registered successfully");
    }
}
