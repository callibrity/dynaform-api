package com.callibrity.ai.dynaform.exception;

/**
 * Exception thrown when a form access token is invalid.
 * Returns 404 instead of 401/403 to avoid leaking existence of exchanges.
 */
public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }

    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}
