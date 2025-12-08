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

import com.callibrity.ai.dynaform.config.OpaqueTokenProperties;
import com.callibrity.ai.dynaform.entity.Exchange;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementation of OpaqueTokenService using AES-GCM encryption.
 * Supports key rotation via key identifiers (kid).
 */
@Service
public class OpaqueTokenServiceImpl implements OpaqueTokenService {

    private static final int GCM_IV_LENGTH = 12; // 96 bits
    private static final int GCM_TAG_LENGTH = 128; // 128 bits
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final String DELIMITER = "|";

    private final Map<String, SecretKey> encryptionKeys = new ConcurrentHashMap<>();
    private final String currentKeyId;
    private final SecureRandom secureRandom;

    public OpaqueTokenServiceImpl(OpaqueTokenProperties properties) {
        this.secureRandom = new SecureRandom();
        this.currentKeyId = properties.getCurrentKeyId();

        // Load keys from configuration
        if (properties.getKeys() == null || properties.getKeys().isEmpty()) {
            throw new IllegalStateException("No encryption keys configured. Please set dynaform.token.encryption.keys in application properties.");
        }

        properties.getKeys().forEach((kid, base64Key) -> {
            try {
                byte[] keyBytes = Base64.getDecoder().decode(base64Key);
                if (keyBytes.length != 32) {
                    throw new IllegalArgumentException("Key " + kid + " must be 32 bytes (256 bits) for AES-256");
                }
                SecretKey key = new SecretKeySpec(keyBytes, "AES");
                encryptionKeys.put(kid, key);
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("Failed to decode encryption key for kid: " + kid, e);
            }
        });

        // Verify current key exists
        if (!encryptionKeys.containsKey(currentKeyId)) {
            throw new IllegalStateException("Current key ID '" + currentKeyId + "' not found in configured keys");
        }
    }

    @Override
    public String generateToken(Exchange exchange) {
        try {
            // Create payload: tokenId|exchangeId|expiresAt
            String tokenId = UUID.randomUUID().toString();
            String payload = tokenId + DELIMITER +
                           exchange.getId() + DELIMITER +
                           exchange.getExpiresAt().toEpochMilli();

            // Encrypt the payload
            SecretKey key = encryptionKeys.get(currentKeyId);
            if (key == null) {
                throw new IllegalStateException("Current encryption key not found: " + currentKeyId);
            }

            // Generate random IV
            byte[] iv = new byte[GCM_IV_LENGTH];
            secureRandom.nextBytes(iv);

            // Initialize cipher
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, parameterSpec);

            // Encrypt
            byte[] plaintext = payload.getBytes(StandardCharsets.UTF_8);
            byte[] ciphertext = cipher.doFinal(plaintext);

            // Combine IV + ciphertext and encode
            ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + ciphertext.length);
            byteBuffer.put(iv);
            byteBuffer.put(ciphertext);
            String encryptedData = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(byteBuffer.array());

            // Return kid.encryptedData
            return currentKeyId + "." + encryptedData;

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate opaque token", e);
        }
    }

    @Override
    public String validateAndExtractExchangeId(String token) throws TokenValidationException {
        try {
            // Extract kid and encrypted data
            String[] parts = token.split("\\.", 2);
            if (parts.length != 2) {
                throw new TokenValidationException("Invalid token format");
            }

            String kid = parts[0];
            String encryptedData = parts[1];

            // Get the key for this kid
            SecretKey key = encryptionKeys.get(kid);
            if (key == null) {
                throw new TokenValidationException("Unknown key ID: " + kid);
            }

            // Decode the encrypted data
            byte[] decoded = Base64.getUrlDecoder().decode(encryptedData);

            // Extract IV and ciphertext
            ByteBuffer byteBuffer = ByteBuffer.wrap(decoded);
            byte[] iv = new byte[GCM_IV_LENGTH];
            byteBuffer.get(iv);
            byte[] ciphertext = new byte[byteBuffer.remaining()];
            byteBuffer.get(ciphertext);

            // Initialize cipher
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, parameterSpec);

            // Decrypt
            byte[] plaintext = cipher.doFinal(ciphertext);
            String payload = new String(plaintext, StandardCharsets.UTF_8);

            // Parse payload: tokenId|exchangeId|expiresAt
            String[] payloadParts = payload.split("\\" + DELIMITER);
            if (payloadParts.length != 3) {
                throw new TokenValidationException("Invalid payload format");
            }

            String exchangeId = payloadParts[1];
            Instant expiresAt;
            try {
                expiresAt = Instant.ofEpochMilli(Long.parseLong(payloadParts[2]));
            } catch (NumberFormatException e) {
                throw new TokenValidationException("Invalid expiration timestamp", e);
            }

            // Check expiration
            if (Instant.now().isAfter(expiresAt)) {
                throw new TokenValidationException("Token has expired");
            }

            return exchangeId;

        } catch (TokenValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new TokenValidationException("Failed to validate token: " + e.getMessage());
        }
    }
}
