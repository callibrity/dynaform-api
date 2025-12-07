package com.callibrity.ai.dynaform.service;

import com.callibrity.ai.dynaform.dto.EncryptedSubmissionResult;

import java.util.Optional;

/**
 * Service for retrieving encrypted submissions:
 * - Providing encrypted payloads for workflow engine retrieval
 * - Supporting metadata-only returns
 */
public interface RetrievalService {

    /**
     * Retrieves the encrypted submission for an exchange.
     * This is called by the workflow engine to get the encrypted form data.
     *
     * @param exchangeId The exchange ID
     * @return Optional containing the encrypted submission result if found
     */
    Optional<EncryptedSubmissionResult> getEncryptedSubmission(String exchangeId);
}
