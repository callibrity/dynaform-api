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
import com.callibrity.ai.dynaform.crypto.TestKeyGenerator;
import com.callibrity.ai.dynaform.dto.CreateExchangeRequest;
import com.callibrity.ai.dynaform.dto.CreateExchangeResponse;
import com.callibrity.ai.dynaform.entity.AccessMode;
import com.callibrity.ai.dynaform.entity.EncryptionScheme;
import com.callibrity.ai.dynaform.entity.ExchangeEntity;
import com.callibrity.ai.dynaform.entity.ExchangeStatus;
import com.callibrity.ai.dynaform.repository.ExchangeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeServiceTest {

    @Mock
    private ExchangeRepository exchangeRepository;

    @Mock
    private TokenService tokenService;

    @Mock
    private TokenServiceProperties tokenProperties;

    @Mock
    private SchemaValidationService schemaValidationService;

    private ExchangeService exchangeService;

    private static final String ML_KEM_768_PUBLIC_KEY = TestKeyGenerator.generateMlKem768PublicKey();
    private static final String RSA_4096_PUBLIC_KEY = TestKeyGenerator.generateRsa4096PublicKey();

    @BeforeEach
    void setUp() {
        exchangeService = new ExchangeServiceImpl(exchangeRepository, tokenService, tokenProperties, schemaValidationService);
    }

    @Test
    void createExchange_withValidRequest_createsExchangeAndReturnsResponse() {
        // Given
        String schema = "{\"type\": \"object\"}";
        CreateExchangeRequest request = new CreateExchangeRequest(
                null,
                schema,
                "Please fill out the form",
                ML_KEM_768_PUBLIC_KEY,
                EncryptionScheme.ML_KEM_768,
                "PT24H",
                AccessMode.PUBLIC_LINK
        );

        when(tokenService.generateToken(any(), any())).thenReturn("test-token");
        when(exchangeRepository.save(any(ExchangeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        CreateExchangeResponse response = exchangeService.createExchange(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.exchangeId()).isNotNull();
        assertThat(response.formAccessToken()).isEqualTo("test-token");
        assertThat(response.formUrl()).contains("/forms/");
        assertThat(response.formUrl()).contains("?token=test-token");

        ArgumentCaptor<ExchangeEntity> exchangeCaptor = ArgumentCaptor.forClass(ExchangeEntity.class);
        verify(exchangeRepository).save(exchangeCaptor.capture());

        ExchangeEntity savedExchange = exchangeCaptor.getValue();
        assertThat(savedExchange.getSchema()).isEqualTo(schema);
        assertThat(savedExchange.getPublicKey()).isEqualTo(ML_KEM_768_PUBLIC_KEY);
        assertThat(savedExchange.getEncryptionScheme()).isEqualTo(EncryptionScheme.ML_KEM_768);
        assertThat(savedExchange.getAccessMode()).isEqualTo(AccessMode.PUBLIC_LINK);
        assertThat(savedExchange.getStatus()).isEqualTo(ExchangeStatus.AWAITING_INPUT);
        assertThat(savedExchange.getExpiresAt()).isNotNull();
        assertThat(savedExchange.getFormAccessTokenId()).isNotNull();
    }

    @Test
    void createExchange_withProvidedExchangeId_usesProvidedId() {
        // Given
        String providedId = "custom-exchange-id";
        CreateExchangeRequest request = new CreateExchangeRequest(
                providedId,
                "{\"type\": \"object\"}",
                "Instructions",
                RSA_4096_PUBLIC_KEY,
                EncryptionScheme.RSA_OAEP_4096,
                "PT24H",
                AccessMode.PUBLIC_LINK
        );

        when(tokenService.generateToken(any(), any())).thenReturn("test-token");
        when(exchangeRepository.save(any(ExchangeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        CreateExchangeResponse response = exchangeService.createExchange(request);

        // Then
        assertThat(response.exchangeId()).isEqualTo(providedId);

        ArgumentCaptor<ExchangeEntity> exchangeCaptor = ArgumentCaptor.forClass(ExchangeEntity.class);
        verify(exchangeRepository).save(exchangeCaptor.capture());
        assertThat(exchangeCaptor.getValue().getId()).isEqualTo(providedId);
    }

    @Test
    void createExchange_withNullTtl_usesDefaultTtl() {
        // Given
        CreateExchangeRequest request = new CreateExchangeRequest(
                null,
                "{\"type\": \"object\"}",
                "Instructions",
                ML_KEM_768_PUBLIC_KEY,
                EncryptionScheme.ML_KEM_768,
                null,
                AccessMode.PUBLIC_LINK
        );

        Duration defaultTtl = Duration.ofHours(48);
        when(tokenProperties.getTtlDefault()).thenReturn(defaultTtl);
        when(tokenService.generateToken(any(), any())).thenReturn("test-token");
        when(exchangeRepository.save(any(ExchangeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        exchangeService.createExchange(request);

        // Then
        verify(tokenService).generateToken(any(), eq(defaultTtl));
    }

    @Test
    void createExchange_withEmptyTtl_usesDefaultTtl() {
        // Given
        CreateExchangeRequest request = new CreateExchangeRequest(
                null,
                "{\"type\": \"object\"}",
                "Instructions",
                ML_KEM_768_PUBLIC_KEY,
                EncryptionScheme.ML_KEM_768,
                "",
                AccessMode.PUBLIC_LINK
        );

        Duration defaultTtl = Duration.ofHours(48);
        when(tokenProperties.getTtlDefault()).thenReturn(defaultTtl);
        when(tokenService.generateToken(any(), any())).thenReturn("test-token");
        when(exchangeRepository.save(any(ExchangeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        exchangeService.createExchange(request);

        // Then
        verify(tokenService).generateToken(any(), eq(defaultTtl));
    }

    @Test
    void createExchange_withInvalidTtl_usesDefaultTtl() {
        // Given
        CreateExchangeRequest request = new CreateExchangeRequest(
                null,
                "{\"type\": \"object\"}",
                "Instructions",
                ML_KEM_768_PUBLIC_KEY,
                EncryptionScheme.ML_KEM_768,
                "invalid-duration",
                AccessMode.PUBLIC_LINK
        );

        Duration defaultTtl = Duration.ofHours(24);
        when(tokenProperties.getTtlDefault()).thenReturn(defaultTtl);
        when(tokenService.generateToken(any(), any())).thenReturn("test-token");
        when(exchangeRepository.save(any(ExchangeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        exchangeService.createExchange(request);

        // Then
        verify(tokenService).generateToken(any(), eq(defaultTtl));
    }

    @Test
    void createExchange_withValidIsoDuration_parsesTtlCorrectly() {
        // Given
        CreateExchangeRequest request = new CreateExchangeRequest(
                null,
                "{\"type\": \"object\"}",
                "Instructions",
                ML_KEM_768_PUBLIC_KEY,
                EncryptionScheme.ML_KEM_768,
                "PT72H",
                AccessMode.PUBLIC_LINK
        );

        when(tokenService.generateToken(any(), any())).thenReturn("test-token");
        when(exchangeRepository.save(any(ExchangeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        exchangeService.createExchange(request);

        // Then
        verify(tokenService).generateToken(any(), eq(Duration.ofHours(72)));
    }

    @Test
    void getExchangeById_whenExists_returnsExchange() {
        // Given
        String exchangeId = "test-exchange-id";
        ExchangeEntity exchange = new ExchangeEntity();
        exchange.setId(exchangeId);
        when(exchangeRepository.findById(exchangeId)).thenReturn(Optional.of(exchange));

        // When
        Optional<ExchangeEntity> result = exchangeService.getExchangeById(exchangeId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(exchangeId);
        verify(exchangeRepository).findById(exchangeId);
    }

    @Test
    void getExchangeById_whenNotExists_returnsEmpty() {
        // Given
        String exchangeId = "non-existent-id";
        when(exchangeRepository.findById(exchangeId)).thenReturn(Optional.empty());

        // When
        Optional<ExchangeEntity> result = exchangeService.getExchangeById(exchangeId);

        // Then
        assertThat(result).isEmpty();
        verify(exchangeRepository).findById(exchangeId);
    }

    @Test
    void getExchangeByTokenId_whenExists_returnsExchange() {
        // Given
        String tokenId = "test-token-id";
        ExchangeEntity exchange = new ExchangeEntity();
        exchange.setFormAccessTokenId(tokenId);
        when(exchangeRepository.findByFormAccessTokenId(tokenId)).thenReturn(Optional.of(exchange));

        // When
        Optional<ExchangeEntity> result = exchangeService.getExchangeByTokenId(tokenId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getFormAccessTokenId()).isEqualTo(tokenId);
        verify(exchangeRepository).findByFormAccessTokenId(tokenId);
    }

    @Test
    void getExchangeByTokenId_whenNotExists_returnsEmpty() {
        // Given
        String tokenId = "non-existent-token-id";
        when(exchangeRepository.findByFormAccessTokenId(tokenId)).thenReturn(Optional.empty());

        // When
        Optional<ExchangeEntity> result = exchangeService.getExchangeByTokenId(tokenId);

        // Then
        assertThat(result).isEmpty();
        verify(exchangeRepository).findByFormAccessTokenId(tokenId);
    }

    @Test
    void markAsCompleted_whenExchangeExists_updatesStatusToCompleted() {
        // Given
        String exchangeId = "test-exchange-id";
        ExchangeEntity exchange = new ExchangeEntity();
        exchange.setId(exchangeId);
        exchange.setStatus(ExchangeStatus.AWAITING_INPUT);

        when(exchangeRepository.findById(exchangeId)).thenReturn(Optional.of(exchange));
        when(exchangeRepository.save(any(ExchangeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        exchangeService.markAsCompleted(exchangeId);

        // Then
        ArgumentCaptor<ExchangeEntity> exchangeCaptor = ArgumentCaptor.forClass(ExchangeEntity.class);
        verify(exchangeRepository).save(exchangeCaptor.capture());
        assertThat(exchangeCaptor.getValue().getStatus()).isEqualTo(ExchangeStatus.COMPLETED);
    }

    @Test
    void markAsCompleted_whenExchangeNotExists_doesNothing() {
        // Given
        String exchangeId = "non-existent-id";
        when(exchangeRepository.findById(exchangeId)).thenReturn(Optional.empty());

        // When
        exchangeService.markAsCompleted(exchangeId);

        // Then
        verify(exchangeRepository, never()).save(any());
    }

    @Test
    void markAsExpired_whenExchangeExists_updatesStatusToExpired() {
        // Given
        String exchangeId = "test-exchange-id";
        ExchangeEntity exchange = new ExchangeEntity();
        exchange.setId(exchangeId);
        exchange.setStatus(ExchangeStatus.AWAITING_INPUT);

        when(exchangeRepository.findById(exchangeId)).thenReturn(Optional.of(exchange));
        when(exchangeRepository.save(any(ExchangeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        exchangeService.markAsExpired(exchangeId);

        // Then
        ArgumentCaptor<ExchangeEntity> exchangeCaptor = ArgumentCaptor.forClass(ExchangeEntity.class);
        verify(exchangeRepository).save(exchangeCaptor.capture());
        assertThat(exchangeCaptor.getValue().getStatus()).isEqualTo(ExchangeStatus.EXPIRED);
    }

    @Test
    void markAsExpired_whenExchangeNotExists_doesNothing() {
        // Given
        String exchangeId = "non-existent-id";
        when(exchangeRepository.findById(exchangeId)).thenReturn(Optional.empty());

        // When
        exchangeService.markAsExpired(exchangeId);

        // Then
        verify(exchangeRepository, never()).save(any());
    }
}
