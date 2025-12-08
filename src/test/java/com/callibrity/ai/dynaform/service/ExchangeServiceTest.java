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

import com.callibrity.ai.dynaform.crypto.TestKeyGenerator;
import com.callibrity.ai.dynaform.dto.CreateExchangeRequest;
import com.callibrity.ai.dynaform.dto.CreateExchangeResponse;
import com.callibrity.ai.dynaform.entity.EncryptionScheme;
import com.callibrity.ai.dynaform.entity.Exchange;
import com.callibrity.ai.dynaform.repository.ExchangeRepository;
import tools.jackson.databind.ObjectMapper;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeServiceTest {

    @Mock
    private ExchangeRepository exchangeRepository;

    @Mock
    private OpaqueTokenService opaqueTokenService;

    @Mock
    private SchemaValidationService schemaValidationService;

    private ExchangeService exchangeService;
    private ObjectMapper objectMapper;

    private static final String ML_KEM_768_PUBLIC_KEY = TestKeyGenerator.generateMlKem768PublicKey();
    private static final String RSA_4096_PUBLIC_KEY = TestKeyGenerator.generateRsa4096PublicKey();

    @BeforeEach
    void setUp() {
        exchangeService = new ExchangeServiceImpl(exchangeRepository, opaqueTokenService, schemaValidationService);
        objectMapper = new ObjectMapper();
    }

    @Test
    void createExchange_withValidRequest_createsExchangeAndReturnsResponse() throws Exception {
        // Given
        var schemaNode = objectMapper.readTree("{\"type\": \"object\"}");
        CreateExchangeRequest request = new CreateExchangeRequest(
                schemaNode,
                "Please fill out the form",
                ML_KEM_768_PUBLIC_KEY,
                EncryptionScheme.ML_KEM_768,
                Duration.ofHours(24)
        );

        when(opaqueTokenService.generateToken(any(Exchange.class))).thenReturn("test-opaque-token");
        when(exchangeRepository.save(any(Exchange.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        CreateExchangeResponse response = exchangeService.createExchange(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.exchangeId()).isNotNull();
        assertThat(response.token()).isEqualTo("test-opaque-token");

        ArgumentCaptor<Exchange> exchangeCaptor = ArgumentCaptor.forClass(Exchange.class);
        verify(exchangeRepository).save(exchangeCaptor.capture());

        Exchange savedExchange = exchangeCaptor.getValue();
        assertThat(savedExchange.getSchema()).isEqualTo(schemaNode);
        assertThat(savedExchange.getPublicKey()).isEqualTo(ML_KEM_768_PUBLIC_KEY);
        assertThat(savedExchange.getEncryptionScheme()).isEqualTo(EncryptionScheme.ML_KEM_768);
        assertThat(savedExchange.getExpiresAt()).isNotNull();

        verify(opaqueTokenService).generateToken(any(Exchange.class));
        verify(schemaValidationService).validateSchema(schemaNode);
    }

    @Test
    void getExchangeById_whenExists_returnsExchange() {
        // Given
        String exchangeId = "test-exchange-id";
        Exchange exchange = mock(Exchange.class);
        when(exchange.getId()).thenReturn(exchangeId);
        when(exchangeRepository.findById(exchangeId)).thenReturn(Optional.of(exchange));

        // When
        Optional<Exchange> result = exchangeService.getExchangeById(exchangeId);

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
        Optional<Exchange> result = exchangeService.getExchangeById(exchangeId);

        // Then
        assertThat(result).isEmpty();
        verify(exchangeRepository).findById(exchangeId);
    }
}
