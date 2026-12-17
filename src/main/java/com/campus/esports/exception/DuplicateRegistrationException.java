package com.campus.esports.exception;

/**
 * Thrown when a participant attempts to register twice for the same tournament or identifier.
 */
public class DuplicateRegistrationException extends RuntimeException {

    /**
     * Constructs a new exception describing the duplicate registration conflict.
     *
     * @param message explanation of the duplicate entry
     */
    public DuplicateRegistrationException(String message) {
        super(message);
    }
}
