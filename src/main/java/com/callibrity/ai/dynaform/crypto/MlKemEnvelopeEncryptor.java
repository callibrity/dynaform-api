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
package com.callibrity.ai.dynaform.crypto;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * ML-KEM (Kyber) envelope encryptor.
 * Uses ML-KEM for key encapsulation and AES-256-GCM for data encryption.
 *
 * NOTE: This is a stub implementation. Real ML-KEM implementation requires
 * a post-quantum cryptography library like Bouncy Castle with PQC support.
 */
public final class MlKemEnvelopeEncryptor implements EnvelopeEncryptor {

    private static final String AES_ALGORITHM = "AES/GCM/NoPadding";
    private static final int AES_KEY_SIZE = 256;
    private static final int GCM_IV_SIZE = 12;
    private static final int GCM_TAG_SIZE = 128;

    private final int securityLevel; // 768 or 1024
    private final int expectedKeySize;
    private final SecureRandom secureRandom;

    public MlKemEnvelopeEncryptor(int securityLevel) {
        this.securityLevel = securityLevel;
        this.expectedKeySize = (securityLevel == 768) ? 1184 : 1568;
        this.secureRandom = new SecureRandom();
    }

    @Override
    public void validatePublicKey(String publicKey) {
        if (publicKey == null || publicKey.isBlank()) {
            throw new IllegalArgumentException("Public key cannot be null or empty");
        }

        try {
            byte[] keyBytes = Base64.getDecoder().decode(publicKey);

            if (keyBytes.length != expectedKeySize) {
                throw new IllegalArgumentException(
                        "ML-KEM-" + securityLevel + " public key must be exactly " + expectedKeySize +
                        " bytes, got " + keyBytes.length);
            }
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("ML-KEM")) {
                throw e;
            }
            throw new IllegalArgumentException("Public key must be base64 encoded", e);
        }
    }

    @Override
    public EncryptionEnvelope encrypt(String plaintext, String publicKey) {
        try {
            // Validate public key first
            validatePublicKey(publicKey);

            // 1. Generate random AES-256 key
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(AES_KEY_SIZE, secureRandom);
            SecretKey aesKey = keyGen.generateKey();

            // 2. Generate random IV for GCM
            byte[] iv = new byte[GCM_IV_SIZE];
            secureRandom.nextBytes(iv);

            // 3. Encrypt plaintext with AES-GCM
            Cipher aesCipher = Cipher.getInstance(AES_ALGORITHM);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_SIZE, iv);
            aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec);
            byte[] ciphertextBytes = aesCipher.doFinal(plaintext.getBytes());

            // Extract tag (last 16 bytes) from ciphertext
            int tagLength = GCM_TAG_SIZE / 8;
            byte[] actualCiphertext = new byte[ciphertextBytes.length - tagLength];
            byte[] tag = new byte[tagLength];
            System.arraycopy(ciphertextBytes, 0, actualCiphertext, 0, actualCiphertext.length);
            System.arraycopy(ciphertextBytes, actualCiphertext.length, tag, 0, tagLength);

            // 4. Encapsulate AES key with ML-KEM public key (STUB)
            // TODO: Replace with actual ML-KEM key encapsulation
            // For now, we'll create a stub encapsulated key
            byte[] stubEncapsulatedKey = new byte[securityLevel == 768 ? 1088 : 1568];
            secureRandom.nextBytes(stubEncapsulatedKey);

            // 5. Create envelope
            return new MlKemEnvelope(
                    Base64.getEncoder().encodeToString(stubEncapsulatedKey),
                    Base64.getEncoder().encodeToString(actualCiphertext),
                    Base64.getEncoder().encodeToString(iv),
                    Base64.getEncoder().encodeToString(tag)
            );

        } catch (Exception e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }
}
