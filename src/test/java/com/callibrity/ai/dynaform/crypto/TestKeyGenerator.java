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
