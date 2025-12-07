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
