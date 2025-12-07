package com.callibrity.ai.dynaform.dto;

/**
 * Request DTO for submitting form data.
 */
public record SubmitFormRequest(
    String formData  // JSON string containing the form data to be validated and encrypted
) {}
