package com.callibrity.ai.dynaform.dto;

import java.time.Instant;

/**
 * Response DTO for retrieving encrypted submissions.
 * Returned to the workflow engine when requesting encrypted form data.
 */
public record EncryptedSubmissionResult(
    String submissionId,
    String exchangeId,
    String encryptionEnvelope,  // JSON string containing the encryption envelope
    Instant submittedAt,
    Instant expiresAt
) {}
