package com.callibrity.ai.dynaform.service;

import java.time.Duration;

public interface TokenService {

    /**
     * Generates a signed form-access token for a given exchange.
     *
     * @param exchangeId The exchange ID to create a token for
     * @param ttl Time-to-live for the token
     * @return A signed token string that can be used to access the form
     */
    String generateToken(String exchangeId, Duration ttl);

    /**
     * Validates a token signature and expiration.
     *
     * @param tokenString The token string to validate
     * @return The parsed and validated FormAccessToken
     * @throws TokenValidationException if the token is invalid or expired
     */
    FormAccessToken validateToken(String tokenString) throws TokenValidationException;

    /**
     * Extracts the exchange ID from a token without full validation.
     * Useful for logging or error handling.
     *
     * @param tokenString The token string
     * @return The exchange ID if parseable, null otherwise
     */
    String extractExchangeId(String tokenString);
}
