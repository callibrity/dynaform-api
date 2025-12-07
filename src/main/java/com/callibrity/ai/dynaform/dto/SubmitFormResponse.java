package com.callibrity.ai.dynaform.dto;

/**
 * Response DTO after successful form submission.
 */
public record SubmitFormResponse(
    String submissionId,
    String message
) {}
