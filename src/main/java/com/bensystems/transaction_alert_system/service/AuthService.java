package com.bensystems.transaction_alert_system.service;

import com.bensystems.transaction_alert_system.dto.LoginResponse;
import com.bensystems.transaction_alert_system.dto.RegisterResponse;
import com.bensystems.transaction_alert_system.dto.LoginRequest;
import com.bensystems.transaction_alert_system.dto.RegisterRequest;
import com.bensystems.transaction_alert_system.dto.RefreshTokenRequest;

/**
 * Service interface for authentication operations.
 * All methods return DTOs, never entities.
 */
public interface AuthService {

    /**
     * Login user with email and password.
     * 
     * @param request LoginRequest containing email and password
     * @return LoginResponse with JWT token and user info
     */
    LoginResponse login(LoginRequest request);

    /**
     * Logout user by invalidating refresh token.
     * 
     * @param refreshToken Token to invalidate
     */
    void logout(String refreshToken);

    /**
     * Refresh JWT token using old token.
     * 
     * @param refreshTokenRequest Contains old token
     * @return LoginResponse with new JWT token
     */
    LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest);

    /**
     * Register a new user.
     * 
     * @param request RegisterRequest with email, username, password
     * @return LoginResponse with JWT token for new user
     */
    RegisterResponse register(RegisterRequest request);
}
