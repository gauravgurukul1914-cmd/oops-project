package com.campus.esports.exception;

/**
 * Thrown when submitted match scores, placements, or kill counts violate format rules.
 */
public class InvalidMatchResultException extends RuntimeException {

    /**
     * Constructs a new exception explaining why the match result is invalid.
     *
     * @param message validation failure details
     */
    public InvalidMatchResultException(String message) {
        super(message);
    }
}
