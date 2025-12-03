package com.bensystems.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class JwtTokenProvider {

    private final String secretKey;
    private final long expirationMs;
    private final UserDetailsService userDetailsService;

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    public JwtTokenProvider(@Value("${jwt.secret:ZmFrZXNlY3JldGtleWZvckpXVA==}") String secretKey,
            @Value("${jwt.expiration:3600000}") long expirationMs,
            UserDetailsService userDetailsService) {
        this.secretKey = secretKey;
        this.expirationMs = expirationMs;
        this.userDetailsService = userDetailsService;

        // Basic validation and guidance for maintainers
        try {
            byte[] keyBytes = Decoders.BASE64.decode(this.secretKey);
            if (keyBytes.length < 32) {
                log.warn(
                        "Configured JWT secret is less than 32 bytes; consider using a stronger, base64-encoded secret or an asymmetric key.");
            }
        } catch (Exception ex) {
            log.warn("Could not validate jwt.secret format (expect base64). Make sure the secret is base64-encoded.",
                    ex);
        }
    }

    private SecretKey getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String username) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSignKey())
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            // JJWT 0.12.3 uses parser().verifyWith() and parseSignedClaims()
            Jwts.parser().verifyWith(getSignKey()).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Do not expose details to callers — log debug for developers.
            log.debug("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    public String getUsernameFromToken(String token) {
        try {
            return Jwts.parser().verifyWith(getSignKey()).build().parseSignedClaims(token).getPayload().getSubject();
        } catch (JwtException | IllegalArgumentException ex) {
            log.debug("Failed to parse JWT token to extract username: {}", ex.getMessage());
            return null;
        }
    }

    public Authentication getAuthentication(String token) {
        if (token == null || !validateToken(token)) {
            return null;
        }
        String username = getUsernameFromToken(token);
        if (username == null) {
            return null;
        }
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }

    // Expose expiration Ms to support returned expiresIn values
    public long getExpirationMs() {
        return this.expirationMs;
    }
}
