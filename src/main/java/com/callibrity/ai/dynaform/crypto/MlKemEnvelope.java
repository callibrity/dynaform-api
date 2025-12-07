package com.callibrity.ai.dynaform.crypto;

/**
 * Encryption envelope for ML-KEM (Kyber) based key encapsulation.
 * ML-KEM encapsulates a shared secret, which is then used with AES-GCM.
 */
public record MlKemEnvelope(
    String encapsulatedKey,  // KEM ciphertext containing the encapsulated shared secret
    String ciphertext,       // Data encrypted with AES-GCM using the shared secret
    String iv,               // Initialization vector for AES-GCM
    String tag               // Authentication tag for AES-GCM
) implements EncryptionEnvelope {
}
