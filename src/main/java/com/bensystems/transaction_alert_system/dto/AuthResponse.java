package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.Role;

/**
 * @deprecated Use LoginResponse instead for authentication responses.
 * 
 *             Naming Convention:
 *             - {@link LoginRequest} / {@link LoginResponse} for login endpoint
 *             - {@link RegisterRequest} / RegisterResponse for registration
 *             endpoint
 *             - Use specific action names instead of generic
 *             "AuthRequest/AuthResponse"
 * 
 *             This class is kept for backward compatibility and will be removed
 *             in v2.0.
 */
// AuthResponse intentionally retained for compatibility; no runtime usage.
// It will be removed in future major release.
@Deprecated(forRemoval = true, since = "1.0.1")
public record AuthResponse(
                String accessToken,
                String refreshToken,
                String username,
                Role role) {
}
