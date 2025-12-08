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


import tools.jackson.databind.JsonNode;

/**
 * Service for validating JSON data against JSON schemas.
 */
public interface SchemaValidationService {

    /**
     * Validates JSON data against a JSON schema.
     *
     * @param schemaJson The JSON schema as a string
     * @param dataJson The JSON data to validate
     * @throws com.callibrity.ai.dynaform.exception.SchemaValidationException if validation fails
     */
    void validate(JsonNode schemaJson, JsonNode dataJson);

    /**
     * Validates that a JSON schema is well-formed and valid.
     *
     * @param schemaJson The JSON schema to validate
     * @throws IllegalArgumentException if the schema is invalid
     */
    void validateSchema(JsonNode schemaJson);
}
