package com.campus.esports.exception;

/**
 * Thrown when schedule or bracket generation is requested without enough enrolled participants.
 */
public class InsufficientParticipantsException extends RuntimeException {

    /**
     * Constructs a new exception detailing the minimum participant requirement.
     *
     * @param message explanation of insufficient participants
     */
    public InsufficientParticipantsException(String message) {
        super(message);
    }
}
