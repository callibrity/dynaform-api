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

import com.callibrity.ai.dynaform.dto.CreateExchangeRequest;
import com.callibrity.ai.dynaform.dto.CreateExchangeResponse;
import com.callibrity.ai.dynaform.entity.Exchange;

import java.util.Optional;

/**
 * Service for managing exchange lifecycle:
 * - Creating exchanges
 * - Validating schemas
 * - Issuing form-access tokens
 * - Managing TTL and status transitions
 */
public interface ExchangeService {

    /**
     * Creates a new exchange from a workflow engine request.
     *
     * @param request The exchange creation request
     * @return Response containing the token and form URL
     */
    CreateExchangeResponse createExchange(CreateExchangeRequest request);

    /**
     * Retrieves an exchange by ID.
     *
     * @param exchangeId The exchange ID
     * @return Optional containing the exchange if found
     */
    Optional<Exchange> getExchangeById(String exchangeId);
}
