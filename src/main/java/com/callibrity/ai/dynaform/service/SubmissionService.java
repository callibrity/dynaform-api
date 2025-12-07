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
package com.callibrity.ai.dynaform.service;

import com.callibrity.ai.dynaform.crypto.EncryptionEnvelope;

/**
 * Service for handling form submissions:
 * - Validating submitted JSON against schema
 * - Encrypting plaintext data
 * - Storing encrypted results
 * - Invalidating tokens if necessary
 * - Enforcing TTL
 */
public interface SubmissionService {

    /**
     * Submits form data for an exchange.
     * Validates the data against the exchange's schema, encrypts it,
     * and stores the encrypted result.
     *
     * @param exchangeId The exchange ID
     * @param formData The form data as JSON string
     * @return The encryption envelope containing the encrypted data
     * @throws IllegalArgumentException if the exchange doesn't exist or is not in AWAITING_INPUT status
     * @throws IllegalStateException if the exchange has expired
     * @throws com.callibrity.ai.dynaform.exception.SchemaValidationException if the data doesn't match the schema
     */
    EncryptionEnvelope submitForm(String exchangeId, String formData);

    /**
     * Checks if a submission already exists for an exchange.
     *
     * @param exchangeId The exchange ID
     * @return true if a submission exists, false otherwise
     */
    boolean hasSubmission(String exchangeId);
}
