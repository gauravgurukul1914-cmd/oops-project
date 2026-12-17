package com.campus.esports.model;

/**
 * Lifecycle states of a campus esports tournament.
 */
public enum TournamentStatus {
    /** Announced tournament whose registration has not opened yet. */
    UPCOMING,
    /** Actively accepting participant enrollments. */
    REGISTRATION_OPEN,
    /** Bracket/schedule generated and matches underway. */
    IN_PROGRESS,
    /** All scheduled matches finished and final standings locked. */
    COMPLETED,
    /** Archived tournament retained for historical viewing only. */
    ARCHIVED
}
