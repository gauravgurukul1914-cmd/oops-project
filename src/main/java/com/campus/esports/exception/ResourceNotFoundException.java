package com.campus.esports.exception;

/**
 * Thrown when a requested tournament, participant, or match cannot be located.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new exception with a descriptive detail message.
     *
     * @param message explanation of the missing resource
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
