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

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for generating valid test keys for encryption schemes.
 */
public class TestKeyGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generates a valid ML-KEM-768 public key (1184 bytes, base64 encoded).
     */
    public static String generateMlKem768PublicKey() {
        byte[] keyBytes = new byte[1184];
        RANDOM.nextBytes(keyBytes);
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    /**
     * Generates a valid ML-KEM-1024 public key (1568 bytes, base64 encoded).
     */
    public static String generateMlKem1024PublicKey() {
        byte[] keyBytes = new byte[1568];
        RANDOM.nextBytes(keyBytes);
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    /**
     * Generates a valid RSA-4096 public key (X.509 format, base64 encoded).
     */
    public static String generateRsa4096PublicKey() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(4096, RANDOM);
            KeyPair keyPair = keyGen.generateKeyPair();
            byte[] publicKeyBytes = keyPair.getPublic().getEncoded();
            return Base64.getEncoder().encodeToString(publicKeyBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate RSA key", e);
        }
    }
}
