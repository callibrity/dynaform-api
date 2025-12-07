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
import com.callibrity.ai.dynaform.entity.EncryptedSubmissionEntity;
import com.callibrity.ai.dynaform.entity.ExchangeEntity;
import com.callibrity.ai.dynaform.entity.ExchangeStatus;
import com.callibrity.ai.dynaform.repository.EncryptedSubmissionRepository;
import com.callibrity.ai.dynaform.repository.ExchangeRepository;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class SubmissionServiceImpl implements SubmissionService {

    private final ExchangeRepository exchangeRepository;
    private final EncryptedSubmissionRepository submissionRepository;
    private final ExchangeService exchangeService;
    private final SchemaValidationService schemaValidationService;
    private final ObjectMapper objectMapper;

    public SubmissionServiceImpl(
            ExchangeRepository exchangeRepository,
            EncryptedSubmissionRepository submissionRepository,
            ExchangeService exchangeService,
            SchemaValidationService schemaValidationService,
            ObjectMapper objectMapper) {
        this.exchangeRepository = exchangeRepository;
        this.submissionRepository = submissionRepository;
        this.exchangeService = exchangeService;
        this.schemaValidationService = schemaValidationService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public EncryptionEnvelope submitForm(String exchangeId, String formData) {
        // Retrieve exchange
        ExchangeEntity exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new IllegalArgumentException("Exchange not found: " + exchangeId));

        // Check if exchange is in valid state
        if (exchange.getStatus() != ExchangeStatus.AWAITING_INPUT) {
            throw new IllegalArgumentException("Exchange is not awaiting input: " + exchangeId);
        }

        // Check if exchange has expired
        if (exchange.getExpiresAt().isBefore(Instant.now())) {
            exchangeService.markAsExpired(exchangeId);
            throw new IllegalStateException("Exchange has expired: " + exchangeId);
        }

        // Validate form data against JSON schema
        schemaValidationService.validate(exchange.getSchema(), formData);

        // Encrypt the form data using the exchange's encryption scheme
        EncryptionEnvelope envelope = exchange.getEncryptionScheme()
                .getEncryptor()
                .encrypt(formData, exchange.getPublicKey());

        // Serialize envelope to JSON
        String envelopeJson;
        try {
            envelopeJson = objectMapper.writeValueAsString(envelope);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize encryption envelope", e);
        }

        // Create and save encrypted submission
        EncryptedSubmissionEntity submission = new EncryptedSubmissionEntity();
        submission.setExchangeId(exchangeId);
        submission.setEncryptionEnvelope(envelopeJson);
        submission.setExpiresAt(exchange.getExpiresAt());
        submissionRepository.save(submission);

        // Mark exchange as completed
        exchangeService.markAsCompleted(exchangeId);

        // Return the encryption envelope
        return envelope;
    }

    @Override
    public boolean hasSubmission(String exchangeId) {
        return submissionRepository.findByExchangeId(exchangeId).isPresent();
    }
}
