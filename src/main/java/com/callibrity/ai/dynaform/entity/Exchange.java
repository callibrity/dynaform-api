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
package com.callibrity.ai.dynaform.entity;

import com.callibrity.ai.dynaform.crypto.EncryptionEnvelope;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class Exchange extends BaseEntity {

// ------------------------------ FIELDS ------------------------------

    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode schema;

    private String instructions;

    private String publicKey;

    @Enumerated(EnumType.STRING)
    private EncryptionScheme encryptionScheme;

    private Instant expiresAt;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private EncryptedSubmission submission;

// --------------------------- CONSTRUCTORS ---------------------------

    public Exchange(JsonNode schema, String instructions, String publicKey, EncryptionScheme encryptionScheme, Duration ttl) {
        this.schema = schema;
        this.instructions = instructions;
        this.publicKey = publicKey;
        this.encryptionScheme = encryptionScheme;
        this.expiresAt = Instant.now().plus(ttl);
    }

// -------------------------- OTHER METHODS --------------------------

    public void complete(EncryptionEnvelope encryptionEnvelope) {
        this.submission = new EncryptedSubmission(encryptionEnvelope);
    }

    public boolean isAwaitingSubmission() {
        return submission == null;
    }

    public boolean isExpired() {
        return expiresAt.isBefore(Instant.now());
    }

}
