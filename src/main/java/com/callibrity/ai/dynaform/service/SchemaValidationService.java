package com.callibrity.ai.dynaform.service;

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
    void validate(String schemaJson, String dataJson);

    /**
     * Validates that a JSON schema is well-formed and valid.
     *
     * @param schemaJson The JSON schema to validate
     * @throws IllegalArgumentException if the schema is invalid
     */
    void validateSchema(String schemaJson);
}
