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
