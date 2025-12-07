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

import java.time.Duration;

public interface TokenService {

    /**
     * Generates a signed form-access token for a given exchange.
     *
     * @param exchangeId The exchange ID to create a token for
     * @param ttl Time-to-live for the token
     * @return A signed token string that can be used to access the form
     */
    String generateToken(String exchangeId, Duration ttl);

    /**
     * Validates a token signature and expiration.
     *
     * @param tokenString The token string to validate
     * @return The parsed and validated FormAccessToken
     * @throws TokenValidationException if the token is invalid or expired
     */
    FormAccessToken validateToken(String tokenString) throws TokenValidationException;

    /**
     * Extracts the exchange ID from a token without full validation.
     * Useful for logging or error handling.
     *
     * @param tokenString The token string
     * @return The exchange ID if parseable, null otherwise
     */
    String extractExchangeId(String tokenString);
}
