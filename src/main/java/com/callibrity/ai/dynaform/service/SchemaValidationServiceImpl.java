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
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SchemaValidationServiceImpl implements SchemaValidationService {

    private final ObjectMapper objectMapper;
    private final JsonSchemaFactory schemaFactory;

    public SchemaValidationServiceImpl() {
        this.objectMapper = new ObjectMapper();
        this.schemaFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
    }

    @Override
    public void validate(String schemaJson, String dataJson) {
        try {
            // Parse schema
            JsonNode schemaNode = objectMapper.readTree(schemaJson);
            JsonSchema schema = schemaFactory.getSchema(schemaNode);

            // Parse data
            JsonNode dataNode = objectMapper.readTree(dataJson);

            // Validate
            Set<ValidationMessage> errors = schema.validate(dataNode);

            if (!errors.isEmpty()) {
                List<String> errorMessages = errors.stream()
                        .map(ValidationMessage::getMessage)
                        .collect(Collectors.toList());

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
    public void validateSchema(String schemaJson) {
        try {
            JsonNode schemaNode = objectMapper.readTree(schemaJson);
            // Attempt to create a schema - this will fail if the schema is invalid
            schemaFactory.getSchema(schemaNode);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON schema: " + e.getMessage(), e);
        }
    }
}
