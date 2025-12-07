package com.callibrity.ai.dynaform.dto;

import com.callibrity.ai.dynaform.entity.AccessMode;
import com.callibrity.ai.dynaform.entity.EncryptionScheme;

/**
 * Response DTO for fetching form schema.
 * Returned to the UI when requesting form details.
 */
public record FormSchemaResponse(
    String exchangeId,
    String schema,              // JSON Schema as string
    String instructions,        // Optional instructions for the form
    String publicKey,           // Public key for encryption
    EncryptionScheme encryptionScheme,
    AccessMode accessMode
) {}
