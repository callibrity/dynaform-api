package com.callibrity.ai.dynaform.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "encrypted_submissions")
public class EncryptedSubmissionEntity {

    @Id
    private String id;

    private String exchangeId;

    @Lob
    private String encryptionEnvelope;

    private Instant submittedAt;

    private Instant expiresAt;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        submittedAt = Instant.now();
    }

    // Getters and Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getExchangeId() {
        return exchangeId;
    }

    public void setExchangeId(String exchangeId) {
        this.exchangeId = exchangeId;
    }

    public String getEncryptionEnvelope() {
        return encryptionEnvelope;
    }

    public void setEncryptionEnvelope(String encryptionEnvelope) {
        this.encryptionEnvelope = encryptionEnvelope;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
