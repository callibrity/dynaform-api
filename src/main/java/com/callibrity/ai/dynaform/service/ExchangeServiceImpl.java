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

import com.callibrity.ai.dynaform.config.TokenServiceProperties;
import com.callibrity.ai.dynaform.dto.CreateExchangeRequest;
import com.callibrity.ai.dynaform.dto.CreateExchangeResponse;
import com.callibrity.ai.dynaform.entity.ExchangeEntity;
import com.callibrity.ai.dynaform.entity.ExchangeStatus;
import com.callibrity.ai.dynaform.repository.ExchangeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class ExchangeServiceImpl implements ExchangeService {

    private final ExchangeRepository exchangeRepository;
    private final TokenService tokenService;
    private final TokenServiceProperties tokenProperties;
    private final SchemaValidationService schemaValidationService;

    public ExchangeServiceImpl(
            ExchangeRepository exchangeRepository,
            TokenService tokenService,
            TokenServiceProperties tokenProperties,
            SchemaValidationService schemaValidationService) {
        this.exchangeRepository = exchangeRepository;
        this.tokenService = tokenService;
        this.tokenProperties = tokenProperties;
        this.schemaValidationService = schemaValidationService;
    }

    @Override
    @Transactional
    public CreateExchangeResponse createExchange(CreateExchangeRequest request) {
        // Validate JSON Schema format
        schemaValidationService.validateSchema(request.schema());

        // Validate public key for the encryption scheme
        request.encryptionScheme()
                .getEncryptor()
                .validatePublicKey(request.publicKey());

        // Parse TTL
        Duration ttl = parseTtl(request.ttl());
        Instant expiresAt = Instant.now().plus(ttl);

        // Create exchange entity
        ExchangeEntity exchange = new ExchangeEntity();
        exchange.setId(request.exchangeId() != null ? request.exchangeId() : UUID.randomUUID().toString());
        exchange.setSchema(request.schema());
        exchange.setInstructions(request.instructions());
        exchange.setPublicKey(request.publicKey());
        exchange.setEncryptionScheme(request.encryptionScheme());
        exchange.setAccessMode(request.accessMode());
        exchange.setExpiresAt(expiresAt);
        exchange.setStatus(ExchangeStatus.AWAITING_INPUT);

        // Generate form-access token
        String token = tokenService.generateToken(exchange.getId(), ttl);

        // Extract token ID from the generated token for storage
        String tokenId = UUID.randomUUID().toString(); // Simple approach for now
        exchange.setFormAccessTokenId(tokenId);

        // Save exchange
        exchangeRepository.save(exchange);

        // Build form URL
        String formUrl = buildFormUrl(exchange.getId(), token);

        return new CreateExchangeResponse(exchange.getId(), token, formUrl);
    }

    @Override
    public Optional<ExchangeEntity> getExchangeById(String exchangeId) {
        return exchangeRepository.findById(exchangeId);
    }

    @Override
    public Optional<ExchangeEntity> getExchangeByTokenId(String tokenId) {
        return exchangeRepository.findByFormAccessTokenId(tokenId);
    }

    @Override
    @Transactional
    public void markAsCompleted(String exchangeId) {
        exchangeRepository.findById(exchangeId).ifPresent(exchange -> {
            exchange.setStatus(ExchangeStatus.COMPLETED);
            exchangeRepository.save(exchange);
        });
    }

    @Override
    @Transactional
    public void markAsExpired(String exchangeId) {
        exchangeRepository.findById(exchangeId).ifPresent(exchange -> {
            exchange.setStatus(ExchangeStatus.EXPIRED);
            exchangeRepository.save(exchange);
        });
    }

    /**
     * Parses TTL from ISO-8601 duration string.
     * Falls back to default TTL if parsing fails.
     */
    private Duration parseTtl(String ttlString) {
        if (ttlString == null || ttlString.isEmpty()) {
            return tokenProperties.getTtlDefault();
        }

        try {
            // Try parsing as ISO-8601 duration (e.g., "PT24H", "P1D")
            return Duration.parse(ttlString);
        } catch (Exception e) {
            // Fall back to default
            return tokenProperties.getTtlDefault();
        }
    }

    /**
     * Builds the form URL for accessing the form.
     * TODO: Make base URL configurable
     */
    private String buildFormUrl(String exchangeId, String token) {
        return "/forms/" + exchangeId + "?token=" + token;
    }
}
