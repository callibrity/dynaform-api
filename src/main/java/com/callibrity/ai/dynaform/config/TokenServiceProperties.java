package com.callibrity.ai.dynaform.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@ConfigurationProperties(prefix = "dynaform.token")
public class TokenServiceProperties {

    private String privateKey;
    private String publicKey;
    private Duration ttlDefault = Duration.ofHours(24);

    public String getPrivateKey() {
        return privateKey;
    }

    public void setPrivateKey(String privateKey) {
        this.privateKey = privateKey;
    }

    public String getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    public Duration getTtlDefault() {
        return ttlDefault;
    }

    public void setTtlDefault(Duration ttlDefault) {
        this.ttlDefault = ttlDefault;
    }
}
