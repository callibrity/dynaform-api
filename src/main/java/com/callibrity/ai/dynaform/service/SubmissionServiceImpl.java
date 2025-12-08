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

import com.callibrity.ai.dynaform.crypto.EncryptionEnvelope;
import com.callibrity.ai.dynaform.entity.Exchange;
import com.callibrity.ai.dynaform.repository.ExchangeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;


@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final ExchangeRepository exchangeRepository;
    private final SchemaValidationService schemaValidationService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void submitForm(String exchangeId, JsonNode formData) {
        var exchange = fetchExchange(exchangeId);

        if (!exchange.isAwaitingSubmission()) {
            throw new IllegalArgumentException("Exchange is not awaiting input: " + exchangeId);
        }

        if (exchange.isExpired()) {
            throw new IllegalStateException("Exchange has expired: " + exchangeId);
        }

        // Validate form data against JSON schema
        schemaValidationService.validate(exchange.getSchema(), formData);

        // Encrypt the form data using the exchange's encryption scheme
        EncryptionEnvelope envelope = exchange.getEncryptionScheme()
                .getEncryptor()
                .encrypt(objectMapper.writeValueAsString(formData), exchange.getPublicKey());

        // Create and save encrypted submission (Hibernate will serialize to JSON)
        exchange.complete(envelope);
    }

    @Override
    public boolean hasSubmission(String exchangeId) {
        // Retrieve exchange
        Exchange exchange = fetchExchange(exchangeId);

        return exchange.getSubmission() != null;
    }

    private Exchange fetchExchange(String exchangeId) {
        return exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new IllegalArgumentException("Exchange not found: " + exchangeId));
    }
}
