package com.callibrity.ai.dynaform.crypto;

/**
 * Performs envelope encryption for a specific encryption scheme.
 * Envelope encryption workflow:
 * 1. Generate random AES-256 symmetric key
 * 2. Encrypt plaintext with AES-GCM using the symmetric key
 * 3. Encrypt the symmetric key with the recipient's public key
 * 4. Return the encryption envelope
 */
public interface EnvelopeEncryptor {

    /**
     * Encrypts plaintext data using envelope encryption.
     *
     * @param plaintext The plaintext data to encrypt
     * @param publicKey The recipient's public key (base64 encoded)
     * @return The encryption envelope containing all necessary data for decryption
     * @throws IllegalArgumentException if the public key is invalid
     */
    EncryptionEnvelope encrypt(String plaintext, String publicKey);

    /**
     * Validates the public key format for this encryption scheme.
     *
     * @param publicKey The public key to validate
     * @throws IllegalArgumentException if the public key is invalid
     */
    void validatePublicKey(String publicKey);
}
