package com.callibrity.ai.dynaform.controller;

import com.callibrity.ai.dynaform.dto.FormSchemaResponse;
import com.callibrity.ai.dynaform.dto.SubmitFormRequest;
import com.callibrity.ai.dynaform.dto.SubmitFormResponse;
import com.callibrity.ai.dynaform.entity.ExchangeEntity;
import com.callibrity.ai.dynaform.service.ExchangeService;
import com.callibrity.ai.dynaform.service.SubmissionService;
import com.callibrity.ai.dynaform.service.TokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for form UI interactions.
 * Handles form schema retrieval and form submissions.
 */
@RestController
@RequestMapping("/forms")
public class FormController {

    private final ExchangeService exchangeService;
    private final SubmissionService submissionService;
    private final TokenService tokenService;

    public FormController(
            ExchangeService exchangeService,
            SubmissionService submissionService,
            TokenService tokenService) {
        this.exchangeService = exchangeService;
        this.submissionService = submissionService;
        this.tokenService = tokenService;
    }

    /**
     * Retrieves form schema and details for a given exchange.
     * GET /forms/{exchangeId}?token=...
     */
    @GetMapping("/{exchangeId}")
    public ResponseEntity<FormSchemaResponse> getFormSchema(
            @PathVariable String exchangeId,
            @RequestParam String token) {

        // Validate token
        try {
            var formAccessToken = tokenService.validateToken(token);
            if (!formAccessToken.getExchangeId().equals(exchangeId)) {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            // Return 404 on invalid token (security requirement - don't leak existence)
            return ResponseEntity.notFound().build();
        }

        // Retrieve exchange
        return exchangeService.getExchangeById(exchangeId)
                .map(this::toFormSchemaResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Submits form data for an exchange.
     * POST /forms/{exchangeId}/submit
     */
    @PostMapping("/{exchangeId}/submit")
    public ResponseEntity<SubmitFormResponse> submitForm(
            @PathVariable String exchangeId,
            @RequestBody SubmitFormRequest request) {

        // Submit form (this validates, encrypts, and stores)
        submissionService.submitForm(exchangeId, request.formData());

        SubmitFormResponse response = new SubmitFormResponse(
                exchangeId,
                "Form submitted successfully"
        );

        return ResponseEntity.ok(response);
    }

    private FormSchemaResponse toFormSchemaResponse(ExchangeEntity exchange) {
        return new FormSchemaResponse(
                exchange.getId(),
                exchange.getSchema(),
                exchange.getInstructions(),
                exchange.getPublicKey(),
                exchange.getEncryptionScheme(),
                exchange.getAccessMode()
        );
    }
}
