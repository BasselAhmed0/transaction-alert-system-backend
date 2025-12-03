package com.bensystems.transaction_alert_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bensystems.transaction_alert_system.model.RefreshToken;
import java.util.Optional;

/**
 * Repository for RefreshToken entities.
 * Supports token lookup, user-based queries, and logout invalidation.
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Find a refresh token by its token string.
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Find a refresh token by user ID.
     */
    Optional<RefreshToken> findByUserId(Long userId);

    /**
     * Delete all refresh tokens for a user (logout invalidation).
     */
    void deleteByUserId(Long userId);
}
