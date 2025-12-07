/*
 * Copyright © ${year} Callibrity, Inc. (contactus@callibrity.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.callibrity.ai.dynaform.service;

import com.callibrity.ai.dynaform.config.TokenServiceProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class Ed25519TokenServiceTest {

    private Ed25519TokenService tokenService;
    private TokenServiceProperties properties;

    @BeforeEach
    void setUp() {
        properties = new TokenServiceProperties();
        properties.setPrivateKey("test-private-key");
        properties.setPublicKey("test-public-key");
        properties.setTtlDefault(Duration.ofHours(24));
        tokenService = new Ed25519TokenService(properties);
    }

    @Test
    @DisplayName("Should generate a valid token with correct format")
    void testGenerateToken_ValidFormat() {
        // Given
        String exchangeId = "test-exchange-123";
        Duration ttl = Duration.ofHours(1);

        // When
        String token = tokenService.generateToken(exchangeId, ttl);

        // Then
        assertNotNull(token, "Token should not be null");
        assertFalse(token.isEmpty(), "Token should not be empty");

        // Token should have two parts separated by a dot
        String[] parts = token.split("\\.");
        assertEquals(2, parts.length, "Token should have exactly 2 parts (payload.signature)");

        // Both parts should be base64 encoded (URL-safe)
        assertDoesNotThrow(() -> Base64.getUrlDecoder().decode(parts[0]),
            "Payload should be valid base64");
        assertDoesNotThrow(() -> Base64.getUrlDecoder().decode(parts[1]),
            "Signature should be valid base64");
    }

    @Test
    @DisplayName("Should generate different tokens for the same exchange (unique token IDs)")
    void testGenerateToken_UniqueTokens() {
        // Given
        String exchangeId = "test-exchange-123";
        Duration ttl = Duration.ofHours(1);

        // When
        String token1 = tokenService.generateToken(exchangeId, ttl);
        String token2 = tokenService.generateToken(exchangeId, ttl);

        // Then
        assertNotEquals(token1, token2, "Each token should be unique even for the same exchange");
    }

    @Test
    @DisplayName("Should validate a correctly generated token")
    void testValidateToken_ValidToken() throws TokenValidationException {
        // Given
        String exchangeId = "test-exchange-456";
        Duration ttl = Duration.ofMinutes(30);
        String token = tokenService.generateToken(exchangeId, ttl);

        // When
        FormAccessToken validatedToken = tokenService.validateToken(token);

        // Then
        assertNotNull(validatedToken, "Validated token should not be null");
        assertEquals(exchangeId, validatedToken.getExchangeId(),
            "Exchange ID should match");
        assertNotNull(validatedToken.getTokenId(), "Token ID should not be null");
        assertNotNull(validatedToken.getExpiresAt(), "Expiration should not be null");
        assertTrue(validatedToken.getExpiresAt().isAfter(Instant.now()),
            "Token should not be expired");
        assertNotNull(validatedToken.getSignature(), "Signature should not be null");
    }

    @Test
    @DisplayName("Should reject null token")
    void testValidateToken_NullToken() {
        // When & Then
        TokenValidationException exception = assertThrows(
            TokenValidationException.class,
            () -> tokenService.validateToken(null),
            "Should throw exception for null token"
        );
        assertEquals("Token is null or empty", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject empty token")
    void testValidateToken_EmptyToken() {
        // When & Then
        TokenValidationException exception = assertThrows(
            TokenValidationException.class,
            () -> tokenService.validateToken(""),
            "Should throw exception for empty token"
        );
        assertEquals("Token is null or empty", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject token with invalid format (missing signature)")
    void testValidateToken_InvalidFormat() {
        // Given
        String invalidToken = "onlyonepartnotseparatedbydot";

        // When & Then
        TokenValidationException exception = assertThrows(
            TokenValidationException.class,
            () -> tokenService.validateToken(invalidToken),
            "Should throw exception for invalid format"
        );
        assertEquals("Invalid token format", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject token with invalid base64 encoding")
    void testValidateToken_InvalidBase64() {
        // Given - not valid base64
        String invalidToken = "!!!invalid!!!.abc123";

        // When & Then
        TokenValidationException exception = assertThrows(
            TokenValidationException.class,
            () -> tokenService.validateToken(invalidToken),
            "Should throw exception for invalid base64"
        );
        assertTrue(exception.getMessage().contains("Invalid base64 encoding") ||
                   exception.getMessage().contains("Invalid token format"));
    }

    @Test
    @DisplayName("Should reject token with tampered payload")
    void testValidateToken_TamperedPayload() {
        // Given
        String exchangeId = "test-exchange-789";
        Duration ttl = Duration.ofHours(1);
        String token = tokenService.generateToken(exchangeId, ttl);

        // Tamper with the payload
        String[] parts = token.split("\\.");
        String tamperedPayload = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("tampered-data".getBytes());
        String tamperedToken = tamperedPayload + "." + parts[1];

        // When & Then
        TokenValidationException exception = assertThrows(
            TokenValidationException.class,
            () -> tokenService.validateToken(tamperedToken),
            "Should throw exception for tampered payload"
        );
        assertTrue(exception.getMessage().contains("Invalid signature") ||
                   exception.getMessage().contains("Invalid payload format"));
    }

    @Test
    @DisplayName("Should reject token with tampered signature")
    void testValidateToken_TamperedSignature() {
        // Given
        String exchangeId = "test-exchange-999";
        Duration ttl = Duration.ofHours(1);
        String token = tokenService.generateToken(exchangeId, ttl);

        // Tamper with the signature
        String[] parts = token.split("\\.");
        String tamperedSignature = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("fake-signature".getBytes());
        String tamperedToken = parts[0] + "." + tamperedSignature;

        // When & Then
        TokenValidationException exception = assertThrows(
            TokenValidationException.class,
            () -> tokenService.validateToken(tamperedToken),
            "Should throw exception for tampered signature"
        );
        assertEquals("Invalid signature", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject expired token")
    void testValidateToken_ExpiredToken() throws InterruptedException {
        // Given - token that expires in 1 second
        String exchangeId = "test-exchange-expired";
        Duration ttl = Duration.ofSeconds(1);
        String token = tokenService.generateToken(exchangeId, ttl);

        // Wait for token to expire
        Thread.sleep(1100);

        // When & Then
        TokenValidationException exception = assertThrows(
            TokenValidationException.class,
            () -> tokenService.validateToken(token),
            "Should throw exception for expired token"
        );
        assertEquals("Token has expired", exception.getMessage());
    }

    @Test
    @DisplayName("Should extract exchange ID from valid token")
    void testExtractExchangeId_ValidToken() {
        // Given
        String exchangeId = "test-exchange-extract";
        Duration ttl = Duration.ofHours(1);
        String token = tokenService.generateToken(exchangeId, ttl);

        // When
        String extractedId = tokenService.extractExchangeId(token);

        // Then
        assertEquals(exchangeId, extractedId, "Should extract correct exchange ID");
    }

    @Test
    @DisplayName("Should return null when extracting from null token")
    void testExtractExchangeId_NullToken() {
        // When
        String extractedId = tokenService.extractExchangeId(null);

        // Then
        assertNull(extractedId, "Should return null for null token");
    }

    @Test
    @DisplayName("Should return null when extracting from empty token")
    void testExtractExchangeId_EmptyToken() {
        // When
        String extractedId = tokenService.extractExchangeId("");

        // Then
        assertNull(extractedId, "Should return null for empty token");
    }

    @Test
    @DisplayName("Should return null when extracting from malformed token")
    void testExtractExchangeId_MalformedToken() {
        // When
        String extractedId = tokenService.extractExchangeId("malformed-token");

        // Then
        assertNull(extractedId, "Should return null for malformed token");
    }

    @Test
    @DisplayName("Should handle different TTL values correctly")
    void testGenerateToken_DifferentTTLs() throws TokenValidationException {
        // Given
        String exchangeId = "test-exchange-ttl";
        Duration shortTtl = Duration.ofMinutes(5);
        Duration longTtl = Duration.ofDays(7);

        // When
        String shortToken = tokenService.generateToken(exchangeId, shortTtl);
        String longToken = tokenService.generateToken(exchangeId, longTtl);

        FormAccessToken shortValidated = tokenService.validateToken(shortToken);
        FormAccessToken longValidated = tokenService.validateToken(longToken);

        // Then
        assertTrue(shortValidated.getExpiresAt().isBefore(longValidated.getExpiresAt()),
            "Short TTL token should expire before long TTL token");

        // Verify they're roughly correct (within 1 second tolerance)
        long shortDiff = Duration.between(Instant.now(), shortValidated.getExpiresAt()).toSeconds();
        long longDiff = Duration.between(Instant.now(), longValidated.getExpiresAt()).toSeconds();

        assertTrue(Math.abs(shortDiff - 300) < 2, "Short TTL should be ~5 minutes");
        assertTrue(Math.abs(longDiff - 604800) < 2, "Long TTL should be ~7 days");
    }

    @Test
    @DisplayName("Should handle special characters in exchange ID")
    void testGenerateToken_SpecialCharactersInExchangeId() throws TokenValidationException {
        // Given
        String exchangeId = "exchange-with-special-chars-!@#$%";
        Duration ttl = Duration.ofHours(1);

        // When
        String token = tokenService.generateToken(exchangeId, ttl);
        FormAccessToken validated = tokenService.validateToken(token);

        // Then
        assertEquals(exchangeId, validated.getExchangeId(),
            "Should preserve special characters in exchange ID");
    }

    @Test
    @DisplayName("Should handle very long exchange IDs")
    void testGenerateToken_LongExchangeId() throws TokenValidationException {
        // Given
        String exchangeId = "x".repeat(500); // Very long ID
        Duration ttl = Duration.ofHours(1);

        // When
        String token = tokenService.generateToken(exchangeId, ttl);
        FormAccessToken validated = tokenService.validateToken(token);

        // Then
        assertEquals(exchangeId, validated.getExchangeId(),
            "Should handle very long exchange IDs");
    }
}
