package com.paypilot.service;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Service
 * File          : AuthTokenService.java
 * Description   : Defines the Java component for AuthTokenService.
 * Author        : Saketh Kumar
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lightweight opaque (non-JWT) token service for session authentication.
 *
 * Tokens are random UUIDs mapped to a user ID in an in-memory store.
 * They are NOT persisted across restarts and have no expiry in this
 * lightweight implementation; extend as needed.
 */
/**
 * Represents the AuthTokenService Java component.
 *
 * @author Saketh Kumar
 */

@Service
public class AuthTokenService {

    private final Map<String, Long> tokenToUserId = new ConcurrentHashMap<>();
    private final Map<Long, String> userIdToToken = new ConcurrentHashMap<>();

    /**
     * Generates a new opaque token for the given user ID, replacing any
     * existing token for that user (single-session model).
     *
     * @param userId the user ID to issue a token for
     * @return the opaque token string
     */
    public String generateToken(Long userId) {
        String token = UUID.randomUUID().toString();
        String previous = userIdToToken.put(userId, token);
        if (previous != null) {
            tokenToUserId.remove(previous);
        }
        tokenToUserId.put(token, userId);
        return token;
    }

    /**
     * Validates a token and returns the associated user ID.
     *
     * @param token the opaque token string
     * @return the user ID, or {@code null} if the token is invalid
     */
    public Long validateToken(String token) {
        if (token == null) {
            return null;
        }
        return tokenToUserId.get(token);
    }

    /**
     * Invalidates the current token for a user (logout).
     *
     * @param userId the user ID to log out
     */
    public void invalidateToken(Long userId) {
        String token = userIdToToken.remove(userId);
        if (token != null) {
            tokenToUserId.remove(token);
        }
    }
}
