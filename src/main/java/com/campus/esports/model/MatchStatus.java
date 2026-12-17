package com.campus.esports.model;

/**
 * Execution state of an individual match.
 */
public enum MatchStatus {
    /** Scheduled and awaiting play. */
    SCHEDULED,
    /** Currently live. */
    IN_PROGRESS,
    /** Final result verified and points awarded. */
    COMPLETED
}
