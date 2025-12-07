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
import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters;
import org.bouncycastle.crypto.params.Ed25519PublicKeyParameters;
import org.bouncycastle.crypto.signers.Ed25519Signer;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
public class Ed25519TokenService implements TokenService {

    private final TokenServiceProperties properties;
    private final Ed25519PrivateKeyParameters privateKey;
    private final Ed25519PublicKeyParameters publicKey;

    public Ed25519TokenService(TokenServiceProperties properties) {
        this.properties = properties;
        // TODO: For now using stub keys - will implement proper key loading in Phase 6
        // In production, these would be loaded from secure configuration
        this.privateKey = stubPrivateKey();
        this.publicKey = stubPublicKey();
    }

    @Override
    public String generateToken(String exchangeId, Duration ttl) {
        String tokenId = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plus(ttl);

        // Create token payload: tokenId|exchangeId|expiresAt
        String payload = tokenId + "|" + exchangeId + "|" + expiresAt.toEpochMilli();

        // Sign the payload
        String signature = signPayload(payload);

        // Return token as: payload.signature (base64 encoded)
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8))
                + "." + signature;

        return token;
    }

    @Override
    public FormAccessToken validateToken(String tokenString) throws TokenValidationException {
        if (tokenString == null || tokenString.isEmpty()) {
            throw new TokenValidationException("Token is null or empty");
        }

        String[] parts = tokenString.split("\\.");
        if (parts.length != 2) {
            throw new TokenValidationException("Invalid token format");
        }

        String payloadBase64 = parts[0];
        String signature = parts[1];

        // Decode payload
        String payload;
        try {
            payload = new String(Base64.getUrlDecoder().decode(payloadBase64), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new TokenValidationException("Invalid base64 encoding", e);
        }

        // Verify signature
        if (!verifySignature(payload, signature)) {
            throw new TokenValidationException("Invalid signature");
        }

        // Parse payload
        String[] payloadParts = payload.split("\\|");
        if (payloadParts.length != 3) {
            throw new TokenValidationException("Invalid payload format");
        }

        String tokenId = payloadParts[0];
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

        return new FormAccessToken(tokenId, exchangeId, expiresAt, signature);
    }

    @Override
    public String extractExchangeId(String tokenString) {
        try {
            if (tokenString == null || tokenString.isEmpty()) {
                return null;
            }

            String[] parts = tokenString.split("\\.");
            if (parts.length != 2) {
                return null;
            }

            String payload = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String[] payloadParts = payload.split("\\|");
            if (payloadParts.length != 3) {
                return null;
            }

            return payloadParts[1];
        } catch (Exception e) {
            return null;
        }
    }

    private String signPayload(String payload) {
        // TODO: Implement actual Ed25519 signing in Phase 6
        // For now, return a stub signature
        Ed25519Signer signer = new Ed25519Signer();
        signer.init(true, privateKey);
        byte[] payloadBytes = payload.getBytes(StandardCharsets.UTF_8);
        signer.update(payloadBytes, 0, payloadBytes.length);
        byte[] signatureBytes = signer.generateSignature();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);
    }

    private boolean verifySignature(String payload, String signatureBase64) {
        try {
            Ed25519Signer verifier = new Ed25519Signer();
            verifier.init(false, publicKey);
            byte[] payloadBytes = payload.getBytes(StandardCharsets.UTF_8);
            verifier.update(payloadBytes, 0, payloadBytes.length);
            byte[] signatureBytes = Base64.getUrlDecoder().decode(signatureBase64);
            return verifier.verifySignature(signatureBytes);
        } catch (Exception e) {
            return false;
        }
    }

    // TODO: Replace with proper key loading in Phase 6
    private Ed25519PrivateKeyParameters stubPrivateKey() {
        // Generate a deterministic key for testing purposes
        byte[] seed = new byte[32];
        for (int i = 0; i < 32; i++) {
            seed[i] = (byte) i;
        }
        return new Ed25519PrivateKeyParameters(seed, 0);
    }

    private Ed25519PublicKeyParameters stubPublicKey() {
        return stubPrivateKey().generatePublicKey();
    }
}
