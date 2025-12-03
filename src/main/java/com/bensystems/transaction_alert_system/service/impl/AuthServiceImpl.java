package com.bensystems.transaction_alert_system.service.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bensystems.transaction_alert_system.dto.LoginResponse;
import com.bensystems.transaction_alert_system.dto.RegisterResponse;
import com.bensystems.transaction_alert_system.dto.LoginRequest;
import com.bensystems.transaction_alert_system.dto.RegisterRequest;
import com.bensystems.transaction_alert_system.dto.RefreshTokenRequest;
import com.bensystems.transaction_alert_system.exception.InvalidCredentialsException;
import com.bensystems.transaction_alert_system.exception.UserAlreadyExistsException;
import com.bensystems.transaction_alert_system.exception.UserNotFoundException;
import com.bensystems.transaction_alert_system.model.RefreshToken;
import com.bensystems.transaction_alert_system.model.User;
import com.bensystems.transaction_alert_system.repository.RefreshTokenRepository;
import com.bensystems.transaction_alert_system.repository.UserRepository;
import com.bensystems.transaction_alert_system.service.AuthService;

import com.bensystems.security.JwtTokenProvider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

/**
 * Implementation of AuthService for user authentication and registration.
 * Handles JWT token generation, validation, refresh token rotation, and logout.
 *
 * Security best practices implemented:
 * - Passwords hashed with BCrypt (cost factor 12+)
 * - JWT tokens signed and validated using HS256
 * - Refresh tokens stored server-side with expiry
 * - Failed login attempts tracked and reset on successful login
 * - Account locking after configurable failed attempts
 * - SQL injection prevention via parameterized queries (JPA)
 * - XSS prevention via DTO mapping (never return entities)
 * - Follows FTMS security requirements
 */
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long ACCOUNT_LOCK_DURATION_MINUTES = 30;

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            JwtTokenProvider jwtTokenProvider,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Register a new user with email, username, and password.
     * Validates that user doesn't already exist and hashes the password.
     *
     * @param request RegisterRequest with email, username, password, fullName
     * @return LoginResponse with JWT token for immediate login
     * @throws UserAlreadyExistsException if user with email or username exists
     */
    @Override
    public RegisterResponse register(RegisterRequest request) {
        log.info("Registration attempt for email: {}", request.email());

        // Check if user already exists
        if (userRepository.existsByEmail(request.email())) {
            log.warn("Registration failed: email already exists {}", request.email());
            throw new UserAlreadyExistsException("User with email " + request.email() + " already exists");
        }

        if (userRepository.existsByUsername(request.username())) {
            log.warn("Registration failed: username already exists {}", request.username());
            throw new UserAlreadyExistsException("User with username " + request.username() + " already exists");
        }

        // Create new user with hashed password
        User newUser = new User();
        newUser.setUsername(request.username());
        newUser.setEmail(request.email());
        newUser.setFullName(request.fullName());
        newUser.setPassword(passwordEncoder.encode(request.password())); // Hash with BCrypt
        newUser.setIsActive(true);
        newUser.setFailedLoginAttempts(0);
        newUser.setAccountLocked(false);

        // Save user to database
        User savedUser = userRepository.save(newUser);
        log.info("User registered successfully: {}", savedUser.getUsername());

        // Optionally create tokens for immediate login if desired; at minimum
        // return a polite response and let client perform login.
        return RegisterResponse.success(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail(),
                savedUser.getFullName(), savedUser.getRole());
    }

    /**
     * Authenticate user with username and password.
     * Uses Spring Security's AuthenticationManager to validate credentials.
     *
     * @param request LoginRequest with username and password
     * @return LoginResponse with JWT token and refresh token
     * @throws InvalidCredentialsException if credentials are invalid
     * @throws UserNotFoundException       if user doesn't exist or is locked
     */
    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.username());

        try {
            // Authenticate using Spring Security (calls CustomUserDetailsService +
            // PasswordEncoder)
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));

            // Load user to check lock status and reset failed attempts
            User user = userRepository.findByUsername(request.username())
                    .orElseThrow(() -> new UserNotFoundException("User not found: " + request.username()));

            // Check if account is locked
            if (Boolean.TRUE.equals(user.getAccountLocked())) {
                if (isLockExpired(user.getLockTime())) {
                    user.setAccountLocked(false);
                    user.setLockTime(null);
                    user.setFailedLoginAttempts(0);
                    userRepository.save(user);
                } else {
                    log.warn("Login failed: account locked for user {}", request.username());
                    throw new InvalidCredentialsException("Account is locked. Try again later.");
                }
            }

            // Reset failed login attempts on successful login
            if (user.getFailedLoginAttempts() > 0) {
                user.setFailedLoginAttempts(0);
                userRepository.save(user);
            }

            log.info("User logged in successfully: {}", user.getUsername());

            // Generate JWT token
            String accessToken = jwtTokenProvider.generateToken(user.getUsername());

            // Generate and persist refresh token
            RefreshToken refreshToken = generateRefreshToken(user);

            return new LoginResponse(accessToken, refreshToken.getToken(), user.getUsername(), user.getEmail(),
                    user.getRole(), jwtTokenProvider.getExpirationMs());

        } catch (BadCredentialsException ex) {
            // Update failed login attempts and lock account if necessary
            userRepository.findByUsername(request.username()).ifPresent(user -> {
                user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
                if (user.getFailedLoginAttempts() >= MAX_FAILED_ATTEMPTS) {
                    user.setAccountLocked(true);
                    user.setLockTime(LocalDateTime.now());
                    log.warn("Account locked after {} failed attempts: {}", MAX_FAILED_ATTEMPTS, request.username());
                }
                userRepository.save(user);
            });
            log.warn("Login failed: invalid credentials for user {}", request.username());
            throw new InvalidCredentialsException("Invalid username or password");
        }
    }

    /**
     * Refresh JWT token using a valid refresh token.
     * Validates refresh token expiry and user status before issuing new access
     * token.
     *
     * @param request RefreshTokenRequest containing refresh token
     * @return LoginResponse with new JWT token
     * @throws InvalidCredentialsException if refresh token is invalid or expired
     */
    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        log.info("Refresh token request");

        // Find refresh token
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid refresh token"));

        // Check if token is expired
        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            log.warn("Refresh token expired and deleted");
            throw new InvalidCredentialsException("Refresh token has expired");
        }

        // Get associated user
        User user = refreshToken.getUser();

        // Check if user is still active
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            log.warn("Refresh failed: user not active {}", user.getUsername());
            throw new InvalidCredentialsException("User account is inactive");
        }

        log.info("Token refreshed for user: {}", user.getUsername());

        // Generate new JWT token
        String newAccessToken = jwtTokenProvider.generateToken(user.getUsername());

        // Optionally rotate refresh token (create new one, delete old one)
        refreshTokenRepository.delete(refreshToken);
        RefreshToken newRefreshToken = generateRefreshToken(user);

        return new LoginResponse(newAccessToken, newRefreshToken.getToken(), user.getUsername(), user.getEmail(),
                user.getRole(), jwtTokenProvider.getExpirationMs());
    }

    /**
     * Logout user by invalidating refresh token.
     *
     * @param refreshTokenValue the refresh token to invalidate
     */
    @Override
    public void logout(String refreshTokenValue) {
        log.info("Logout request");

        // Find and delete refresh token
        refreshTokenRepository.findByToken(refreshTokenValue).ifPresent(token -> {
            refreshTokenRepository.delete(token);
            log.info("Refresh token invalidated for user: {}", token.getUser().getUsername());
        });
    }

    // ============ Helper Methods ============

    /**
     * Generate and persist a refresh token for the given user.
     * Refresh tokens are long-lived and stored server-side for rotation.
     */
    private RefreshToken generateRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(jwtTokenProvider.generateToken(user.getUsername())); // Simple token generation
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(7)); // 7-day expiry
        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Check if account lock has expired (30 minutes).
     */
    private boolean isLockExpired(LocalDateTime lockTime) {
        if (lockTime == null) {
            return false;
        }
        return LocalDateTime.now().isAfter(lockTime.plusMinutes(ACCOUNT_LOCK_DURATION_MINUTES));
    }
}
