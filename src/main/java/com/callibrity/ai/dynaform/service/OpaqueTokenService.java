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

import com.callibrity.ai.dynaform.entity.Exchange;

/**
 * Service for generating and validating opaque tokens for form access.
 * Tokens are encrypted to prevent clients from seeing the exchange ID or expiration.
 */
public interface OpaqueTokenService {

    /**
     * Generates an opaque token for accessing a form exchange.
     * The token contains the exchange ID and expiration, but is encrypted
     * so clients cannot see these values.
     *
     * @param exchange The exchange to create a token for
     * @return An opaque, encrypted token string
     */
    String generateToken(Exchange exchange);

    /**
     * Validates an opaque token and extracts the exchange ID.
     *
     * @param token The opaque token to validate
     * @return The exchange ID from the token
     * @throws TokenValidationException if the token is invalid, expired, or cannot be decrypted
     */
    String validateAndExtractExchangeId(String token) throws TokenValidationException;
}
