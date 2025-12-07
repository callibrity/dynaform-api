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
