package com.callibrity.ai.dynaform.crypto;

/**
 * Encryption envelope for AES-GCM based envelope encryption.
 * Used when the symmetric key is encrypted with RSA-OAEP.
 */
public record AesGcmEnvelope(
    String encryptedKey,  // Symmetric key encrypted with recipient's public key
    String ciphertext,    // Data encrypted with AES-GCM
    String iv,            // Initialization vector for AES-GCM
    String tag            // Authentication tag for AES-GCM
) implements EncryptionEnvelope {
}
