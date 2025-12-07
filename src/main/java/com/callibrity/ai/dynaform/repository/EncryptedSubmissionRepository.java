package com.callibrity.ai.dynaform.repository;

import com.callibrity.ai.dynaform.entity.EncryptedSubmissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface EncryptedSubmissionRepository extends JpaRepository<EncryptedSubmissionEntity, String> {

    Optional<EncryptedSubmissionEntity> findByExchangeId(String exchangeId);

    List<EncryptedSubmissionEntity> findByExpiresAtBefore(Instant expiresAt);
}
