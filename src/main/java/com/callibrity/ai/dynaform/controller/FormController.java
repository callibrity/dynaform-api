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
package com.callibrity.ai.dynaform.controller;

import com.callibrity.ai.dynaform.dto.FormSchemaResponse;
import com.callibrity.ai.dynaform.dto.SubmitFormRequest;
import com.callibrity.ai.dynaform.entity.Exchange;
import com.callibrity.ai.dynaform.exception.ExchangeNotFoundException;
import com.callibrity.ai.dynaform.service.ExchangeService;
import com.callibrity.ai.dynaform.service.OpaqueTokenService;
import com.callibrity.ai.dynaform.service.SubmissionService;
import com.callibrity.ai.dynaform.service.TokenValidationException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for form UI interactions.
 * Handles form schema retrieval and form submissions.
 */
@RestController
@RequestMapping("/forms")
public class FormController {

    private final ExchangeService exchangeService;
    private final SubmissionService submissionService;
    private final OpaqueTokenService opaqueTokenService;

    public FormController(
            ExchangeService exchangeService,
            SubmissionService submissionService,
            OpaqueTokenService opaqueTokenService) {
        this.exchangeService = exchangeService;
        this.submissionService = submissionService;
        this.opaqueTokenService = opaqueTokenService;
    }

    /**
     * Retrieves form schema and details for a given exchange.
     * GET /forms?token=...
     * The exchangeId is extracted from the opaque token.
     */
    @GetMapping
    public FormSchemaResponse getFormSchema(@RequestParam String token) throws TokenValidationException {
        // Validate token and extract exchangeId
        var exchangeId = opaqueTokenService.validateAndExtractExchangeId(token);

        // Retrieve exchange
        Exchange exchange = exchangeService.getExchangeById(exchangeId)
                .orElseThrow(() -> new ExchangeNotFoundException(exchangeId));

        return toFormSchemaResponse(exchange);
    }

    /**
     * Submits form data for an exchange.
     * POST /forms/submit?token=...
     * The exchangeId is extracted from the opaque token.
     */
    @PostMapping("/submit")
    public void submitForm(@RequestParam String token, @RequestBody SubmitFormRequest request) throws TokenValidationException {
        var exchangeId = opaqueTokenService.validateAndExtractExchangeId(token);

        submissionService.submitForm(exchangeId, request.formData());
    }

    private FormSchemaResponse toFormSchemaResponse(Exchange exchange) {
        return new FormSchemaResponse(
                exchange.getId(),
                exchange.getSchema(),
                exchange.getInstructions()
        );
    }
}
