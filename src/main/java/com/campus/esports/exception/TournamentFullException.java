package com.campus.esports.exception;

/**
 * Thrown when attempting to enroll a participant into a tournament that has reached capacity.
 */
public class TournamentFullException extends RuntimeException {

    /**
     * Constructs a new exception with a capacity error message.
     *
     * @param message explanation of the capacity limit breach
     */
    public TournamentFullException(String message) {
        super(message);
    }
}
