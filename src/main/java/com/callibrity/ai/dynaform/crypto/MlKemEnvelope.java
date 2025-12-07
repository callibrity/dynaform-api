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
