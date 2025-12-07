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
