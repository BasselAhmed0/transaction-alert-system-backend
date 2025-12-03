package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.Role;

/**
 * Login response DTO returned after successful authentication.
 * Contains JWT access token, refresh token, and user information.
 */
public record LoginResponse(
                String accessToken,
                String refreshToken,
                String username,
                String email,
                Role role,
                Long expiresIn) {
}
