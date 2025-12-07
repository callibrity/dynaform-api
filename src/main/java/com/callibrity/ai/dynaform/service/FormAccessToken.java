package com.callibrity.ai.dynaform.service;

import java.time.Instant;

public class FormAccessToken {
    private String tokenId;
    private String exchangeId;
    private Instant expiresAt;
    private String signature;

    public FormAccessToken() {
    }

    public FormAccessToken(String tokenId, String exchangeId, Instant expiresAt, String signature) {
        this.tokenId = tokenId;
        this.exchangeId = exchangeId;
        this.expiresAt = expiresAt;
        this.signature = signature;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public String getExchangeId() {
        return exchangeId;
    }

    public void setExchangeId(String exchangeId) {
        this.exchangeId = exchangeId;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }
}
