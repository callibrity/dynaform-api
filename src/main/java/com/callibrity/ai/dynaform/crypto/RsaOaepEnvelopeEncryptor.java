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

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * RSA-OAEP envelope encryptor.
 * Uses RSA-OAEP-4096 for key encapsulation and AES-256-GCM for data encryption.
 */
public final class RsaOaepEnvelopeEncryptor implements EnvelopeEncryptor {

    private static final String RSA_ALGORITHM = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final String AES_ALGORITHM = "AES/GCM/NoPadding";
    private static final int AES_KEY_SIZE = 256;
    private static final int GCM_IV_SIZE = 12;
    private static final int GCM_TAG_SIZE = 128;

    private final SecureRandom secureRandom;
    private final ObjectMapper objectMapper;

    public RsaOaepEnvelopeEncryptor() {
        this.secureRandom = new SecureRandom();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void validatePublicKey(String publicKey) {
        if (publicKey == null || publicKey.isBlank()) {
            throw new IllegalArgumentException("Public key cannot be null or empty");
        }

        try {
            byte[] keyBytes = Base64.getDecoder().decode(publicKey);
            // RSA-4096 public key is typically ~550 bytes (in X.509 format)
            if (keyBytes.length < 400 || keyBytes.length > 700) {
                throw new IllegalArgumentException("RSA public key has unexpected length: " + keyBytes.length);
            }

            // Try to parse it as an RSA public key
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            keyFactory.generatePublic(keySpec);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Public key must be base64 encoded", e);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid RSA public key", e);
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

            // 4. Encrypt AES key with RSA public key
            byte[] publicKeyBytes = Base64.getDecoder().decode(publicKey);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
            PublicKey rsaPublicKey = keyFactory.generatePublic(keySpec);

            Cipher rsaCipher = Cipher.getInstance(RSA_ALGORITHM);
            rsaCipher.init(Cipher.ENCRYPT_MODE, rsaPublicKey);
            byte[] encryptedKey = rsaCipher.doFinal(aesKey.getEncoded());

            // 5. Create envelope
            return new AesGcmEnvelope(
                    Base64.getEncoder().encodeToString(encryptedKey),
                    Base64.getEncoder().encodeToString(actualCiphertext),
                    Base64.getEncoder().encodeToString(iv),
                    Base64.getEncoder().encodeToString(tag)
            );

        } catch (Exception e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }
}
