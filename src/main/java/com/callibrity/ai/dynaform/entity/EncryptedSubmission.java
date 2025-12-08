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
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EncryptedSubmission extends BaseEntity {

// ------------------------------ FIELDS ------------------------------

    @JdbcTypeCode(SqlTypes.JSON)
    private EncryptionEnvelope encryptionEnvelope;

// --------------------------- CONSTRUCTORS ---------------------------

    public EncryptedSubmission(EncryptionEnvelope encryptionEnvelope) {
        this.encryptionEnvelope = encryptionEnvelope;
    }

}
