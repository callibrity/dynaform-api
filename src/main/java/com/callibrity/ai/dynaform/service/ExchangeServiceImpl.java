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
import com.callibrity.ai.dynaform.repository.ExchangeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExchangeServiceImpl implements ExchangeService {

// ------------------------------ FIELDS ------------------------------

    private final ExchangeRepository exchangeRepository;
    private final OpaqueTokenService opaqueTokenService;
    private final SchemaValidationService schemaValidationService;

// ------------------------ INTERFACE METHODS ------------------------

// --------------------- Interface ExchangeService ---------------------

    @Override
    @Transactional
    public CreateExchangeResponse createExchange(CreateExchangeRequest request) {
        // Validate JSON Schema format
        schemaValidationService.validateSchema(request.schema());

        request.encryptionScheme()
                .getEncryptor()
                .validatePublicKey(request.publicKey());

        var exchange = new Exchange(
                request.schema(),
                request.instructions(),
                request.publicKey(),
                request.encryptionScheme(),
                request.ttl());

        // Save exchange first to ensure ID is generated
        exchangeRepository.save(exchange);

        // Generate opaque form-access token
        var token = opaqueTokenService.generateToken(exchange);

        return new CreateExchangeResponse(exchange.getId(), token);
    }

    @Override
    public Optional<Exchange> getExchangeById(String exchangeId) {
        return exchangeRepository.findById(exchangeId);
    }

}
