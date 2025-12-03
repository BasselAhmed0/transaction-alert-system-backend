package com.bensystems.transaction_alert_system.service;

import java.util.Optional;

import com.bensystems.transaction_alert_system.model.RefreshToken;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(Long userId);

    Optional<RefreshToken> findByToken(String token);

    RefreshToken verifyExpiration(RefreshToken token);

    void deleteByUserId(Long userId);

}
