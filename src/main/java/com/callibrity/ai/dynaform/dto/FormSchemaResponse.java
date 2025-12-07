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
