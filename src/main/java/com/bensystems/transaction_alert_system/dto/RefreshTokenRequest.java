package com.bensystems.transaction_alert_system.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Refresh token request DTO for obtaining a new access token.
 * The refresh token is a long-lived token stored server-side for rotation.
 */
public record RefreshTokenRequest(
        @NotBlank(message = "Refresh token is required") String refreshToken) {
}
