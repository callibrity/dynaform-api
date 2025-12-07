package com.callibrity.ai.dynaform.repository;

import com.callibrity.ai.dynaform.entity.ExchangeEntity;
import com.callibrity.ai.dynaform.entity.ExchangeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExchangeRepository extends JpaRepository<ExchangeEntity, String> {

    Optional<ExchangeEntity> findByFormAccessTokenId(String formAccessTokenId);

    List<ExchangeEntity> findByStatusAndExpiresAtBefore(ExchangeStatus status, Instant expiresAt);
}
