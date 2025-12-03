package com.bensystems.transaction_alert_system.controller;

import org.springframework.web.bind.annotation.RestController;

import com.bensystems.transaction_alert_system.dto.ApiResponse;
import com.bensystems.transaction_alert_system.dto.LoginRequest;
import com.bensystems.transaction_alert_system.dto.RegisterRequest;
import com.bensystems.transaction_alert_system.dto.RefreshTokenRequest;
import com.bensystems.transaction_alert_system.dto.LoginResponse;
import com.bensystems.transaction_alert_system.dto.RegisterResponse;
import com.bensystems.transaction_alert_system.service.AuthService;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Authentication controller for user registration, login, token refresh, and
 * logout.
 * Follows FTMS security requirements and REST best practices.
 *
 * All responses are wrapped in ApiResponse for consistency.
 * All endpoints return appropriate HTTP status codes:
 * - 201 Created: successful registration
 * - 200 OK: successful login, refresh, logout
 * - 400 Bad Request: validation failures
 * - 401 Unauthorized: invalid credentials
 * - 409 Conflict: user already exists
 *
 * Note: AuthResponse is deprecated in favor of LoginResponse/RegisterResponse.
 * This will be updated once AuthService interface is refactored to use specific
 * response types per endpoint.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register a new user account.
     *
     * @param request RegisterRequest with username, email, password, fullName
     * @return ApiResponse with `RegisterResponse` on success
     *         Status 201 CREATED on success, 400 BAD_REQUEST on validation errors,
     *         409 CONFLICT if user already exists
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registration attempt for email: {}", request.email());
        RegisterResponse registerResponse = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(registerResponse, "User registered successfully"));
    }

    /**
     * Authenticate user and issue JWT tokens.
     *
     * @param request LoginRequest with username and password
     * @return ApiResponse with `LoginResponse` containing JWT access token and
     *         refresh token
     *         Status 200 OK on success, 401 UNAUTHORIZED on invalid credentials
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login attempt for user: {}", request.username());
        LoginResponse loginResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok(loginResponse, "Login successful"));
    }

    /**
     * Refresh an expired or expiring JWT access token using a valid refresh token.
     * Refresh tokens are long-lived and stored server-side for rotation.
     *
     * @param request RefreshTokenRequest containing the refresh token
     * @return ApiResponse with `LoginResponse` containing new JWT tokens
     *         Status 200 OK on success, 401 UNAUTHORIZED if refresh token is
     *         invalid
     *         or expired
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Token refresh requested");
        LoginResponse loginResponse = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.ok(loginResponse, "Token refreshed successfully"));
    }

    /**
     * Logout user by invalidating their refresh token.
     * Requires authentication (JWT token in Authorization header).
     *
     * @return ApiResponse with success message
     *         Status 200 OK on success, 401 UNAUTHORIZED if not authenticated
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader(name = "Refresh-Token", required = false) String refreshToken) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            log.info("Logout attempt for user: {}", auth.getName());
        }
        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(ApiResponse.ok(null, "Logged out successfully"));
    }

}
