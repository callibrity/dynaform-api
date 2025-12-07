package com.callibrity.ai.dynaform.exception;

import java.util.List;

/**
 * Exception thrown when JSON data fails schema validation.
 */
public class SchemaValidationException extends RuntimeException {

    private final List<String> validationErrors;

    public SchemaValidationException(String message, List<String> validationErrors) {
        super(message);
        this.validationErrors = validationErrors;
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }
}
