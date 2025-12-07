package com.callibrity.ai.dynaform.config;

import com.callibrity.ai.dynaform.entity.EncryptionScheme;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "dynaform.encryption")
public class EncryptionProperties {

    private EncryptionScheme defaultScheme = EncryptionScheme.ML_KEM_768;

    public EncryptionScheme getDefaultScheme() {
        return defaultScheme;
    }

    public void setDefaultScheme(EncryptionScheme defaultScheme) {
        this.defaultScheme = defaultScheme;
    }
}
