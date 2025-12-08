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
package com.callibrity.ai.dynaform.service;

import com.callibrity.ai.dynaform.exception.SchemaValidationException;

import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SchemaValidationServiceImpl implements SchemaValidationService {

// ------------------------------ FIELDS ------------------------------

    private final JsonSchemaFactory schemaFactory;

// --------------------------- CONSTRUCTORS ---------------------------

    public SchemaValidationServiceImpl() {
        this.schemaFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
    }

// ------------------------ INTERFACE METHODS ------------------------

// --------------------- Interface SchemaValidationService ---------------------

    @Override
    public void validate(JsonNode schemaNode, JsonNode dataNode) {
        try {
            // Parse schema
            var schema = schemaFactory.getSchema(schemaNode.toString());

            // Validate
            Set<ValidationMessage> errors = schema.validate(dataNode.toString(), InputFormat.JSON);

            if (!errors.isEmpty()) {
                var errorMessages = errors.stream()
                        .map(ValidationMessage::getMessage)
                        .toList();

                throw new SchemaValidationException(
                        "JSON data validation failed: " + errorMessages.size() + " error(s)",
                        errorMessages
                );
            }
        } catch (SchemaValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to validate JSON data", e);
        }
    }

    @Override
    public void validateSchema(JsonNode schemaNode) {
        try {
            // Attempt to create a schema - this will fail if the schema is invalid
            schemaFactory.getSchema(schemaNode.toString());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON schema: " + e.getMessage(), e);
        }
    }

}
