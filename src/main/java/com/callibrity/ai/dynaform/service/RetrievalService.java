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

import com.callibrity.ai.dynaform.dto.EncryptedSubmissionResult;

import java.util.Optional;

/**
 * Service for retrieving encrypted submissions:
 * - Providing encrypted payloads for workflow engine retrieval
 * - Supporting metadata-only returns
 */
public interface RetrievalService {

    /**
     * Retrieves the encrypted submission for an exchange.
     * This is called by the workflow engine to get the encrypted form data.
     *
     * @param exchangeId The exchange ID
     * @return Optional containing the encrypted submission result if found
     */
    Optional<EncryptedSubmissionResult> getEncryptedSubmission(String exchangeId);
}
