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
package com.callibrity.ai.dynaform.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Configuration properties for opaque token encryption.
 * Supports multiple encryption keys for rotation.
 */
@Component
@ConfigurationProperties(prefix = "dynaform.token.encryption")
public class OpaqueTokenProperties {

    /**
     * The current key ID to use for encrypting new tokens.
     */
    private String currentKeyId = "v1";

    /**
     * Map of key IDs to Base64-encoded AES-256 keys (32 bytes).
     * Example:
     *   v1: "base64-encoded-32-byte-key"
     *   v2: "base64-encoded-32-byte-key"
     */
    private Map<String, String> keys;

    public String getCurrentKeyId() {
        return currentKeyId;
    }

    public void setCurrentKeyId(String currentKeyId) {
        this.currentKeyId = currentKeyId;
    }

    public Map<String, String> getKeys() {
        return keys;
    }

    public void setKeys(Map<String, String> keys) {
        this.keys = keys;
    }
}
