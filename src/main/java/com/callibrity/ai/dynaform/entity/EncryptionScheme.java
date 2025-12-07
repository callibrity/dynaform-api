package com.callibrity.ai.dynaform.entity;

import com.callibrity.ai.dynaform.crypto.EnvelopeEncryptor;
import com.callibrity.ai.dynaform.crypto.MlKemEnvelopeEncryptor;
import com.callibrity.ai.dynaform.crypto.RsaOaepEnvelopeEncryptor;

/**
 * Encryption schemes supported by the system.
 * Each enum instance acts as a factory for its corresponding encryptor implementation.
 */
public enum EncryptionScheme {
    ML_KEM_768(new MlKemEnvelopeEncryptor(768)),       // NIST-standardized post-quantum, recommended baseline
    ML_KEM_1024(new MlKemEnvelopeEncryptor(1024)),     // Higher security post-quantum
    RSA_OAEP_4096(new RsaOaepEnvelopeEncryptor());     // Legacy/compatibility support

    private final EnvelopeEncryptor encryptor;

    EncryptionScheme(EnvelopeEncryptor encryptor) {
        this.encryptor = encryptor;
    }

    /**
     * Gets the encryptor implementation for this encryption scheme.
     *
     * @return The envelope encryptor
     */
    public EnvelopeEncryptor getEncryptor() {
        return encryptor;
    }
}
