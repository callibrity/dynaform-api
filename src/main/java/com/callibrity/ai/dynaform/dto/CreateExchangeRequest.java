package com.callibrity.ai.dynaform.dto;

import com.callibrity.ai.dynaform.entity.AccessMode;
import com.callibrity.ai.dynaform.entity.EncryptionScheme;

/**
 * Request DTO for creating a new exchange from the workflow engine.
 */
public record CreateExchangeRequest(
    String exchangeId,
    String schema,              // JSON Schema as string
    String instructions,
    String publicKey,
    EncryptionScheme encryptionScheme,
    String ttl,                 // ISO-8601 duration or timestamp
    AccessMode accessMode
) {}
