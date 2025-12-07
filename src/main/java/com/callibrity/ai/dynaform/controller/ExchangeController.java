package com.callibrity.ai.dynaform.controller;

import com.callibrity.ai.dynaform.dto.CreateExchangeRequest;
import com.callibrity.ai.dynaform.dto.CreateExchangeResponse;
import com.callibrity.ai.dynaform.dto.EncryptedSubmissionResult;
import com.callibrity.ai.dynaform.service.ExchangeService;
import com.callibrity.ai.dynaform.service.RetrievalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for workflow engine interactions.
 * Handles exchange creation and result retrieval.
 */
@RestController
@RequestMapping("/exchanges")
public class ExchangeController {

    private final ExchangeService exchangeService;
    private final RetrievalService retrievalService;

    public ExchangeController(ExchangeService exchangeService, RetrievalService retrievalService) {
        this.exchangeService = exchangeService;
        this.retrievalService = retrievalService;
    }

    /**
     * Creates a new exchange from the workflow engine.
     * POST /exchanges
     */
    @PostMapping
    public ResponseEntity<CreateExchangeResponse> createExchange(@RequestBody CreateExchangeRequest request) {
        CreateExchangeResponse response = exchangeService.createExchange(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves the encrypted submission result for an exchange.
     * GET /exchanges/{exchangeId}/result
     */
    @GetMapping("/{exchangeId}/result")
    public ResponseEntity<EncryptedSubmissionResult> getResult(@PathVariable String exchangeId) {
        return retrievalService.getEncryptedSubmission(exchangeId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
