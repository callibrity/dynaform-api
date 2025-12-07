package com.callibrity.ai.dynaform.service;

import com.callibrity.ai.dynaform.dto.CreateExchangeRequest;
import com.callibrity.ai.dynaform.dto.CreateExchangeResponse;
import com.callibrity.ai.dynaform.entity.ExchangeEntity;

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
    Optional<ExchangeEntity> getExchangeById(String exchangeId);

    /**
     * Retrieves an exchange by form access token ID.
     *
     * @param tokenId The token ID
     * @return Optional containing the exchange if found
     */
    Optional<ExchangeEntity> getExchangeByTokenId(String tokenId);

    /**
     * Marks an exchange as completed.
     *
     * @param exchangeId The exchange ID
     */
    void markAsCompleted(String exchangeId);

    /**
     * Marks an exchange as expired.
     *
     * @param exchangeId The exchange ID
     */
    void markAsExpired(String exchangeId);
}
