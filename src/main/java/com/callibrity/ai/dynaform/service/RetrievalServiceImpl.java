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
import com.callibrity.ai.dynaform.entity.EncryptedSubmissionEntity;
import com.callibrity.ai.dynaform.repository.EncryptedSubmissionRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RetrievalServiceImpl implements RetrievalService {

    private final EncryptedSubmissionRepository submissionRepository;

    public RetrievalServiceImpl(EncryptedSubmissionRepository submissionRepository) {
        this.submissionRepository = submissionRepository;
    }

    @Override
    public Optional<EncryptedSubmissionResult> getEncryptedSubmission(String exchangeId) {
        return submissionRepository.findByExchangeId(exchangeId)
                .map(this::toEncryptedSubmissionResult);
    }

    private EncryptedSubmissionResult toEncryptedSubmissionResult(EncryptedSubmissionEntity entity) {
        return new EncryptedSubmissionResult(
                entity.getId(),
                entity.getExchangeId(),
                entity.getEncryptionEnvelope(),
                entity.getSubmittedAt(),
                entity.getExpiresAt()
        );
    }
}
