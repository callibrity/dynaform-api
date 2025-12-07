package com.callibrity.ai.dynaform.dto;

/**
 * Response DTO after creating an exchange.
 * Contains the token and URL for accessing the form.
 */
public record CreateExchangeResponse(
    String exchangeId,
    String formAccessToken,
    String formUrl
) {}
