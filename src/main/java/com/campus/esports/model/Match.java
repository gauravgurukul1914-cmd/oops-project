package com.campus.esports.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Abstract base entity representing any competitive match within a tournament.
 * Subclasses specialize scoring rules, participant structure, and format semantics.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "matchType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = KnockoutMatch.class, name = "KNOCKOUT"),
    @JsonSubTypes.Type(value = LeagueMatch.class, name = "LEAGUE"),
    @JsonSubTypes.Type(value = BattleRoyaleMatch.class, name = "BATTLE_ROYALE")
})
public abstract class Match {

    private String id;
    private String tournamentId;
    private int roundNumber;
    private MatchStatus status;
    private Instant scheduledTime;
    private String winnerId;

    /**
     * Default constructor required for Jackson polymorphic deserialization.
     */
    protected Match() {
    }

    /**
     * Constructs and validates shared match metadata.
     *
     * @param id            unique match id
     * @param tournamentId  parent tournament id
     * @param roundNumber   1-based round number
     * @param status        initial match status
     * @param scheduledTime scheduled UTC timestamp
     * @param winnerId      optional winner participant id (null until completed)
     */
    protected Match(
            String id,
            String tournamentId,
            int roundNumber,
            MatchStatus status,
            Instant scheduledTime,
            String winnerId) {
        setId(id);
        setTournamentId(tournamentId);
        setRoundNumber(roundNumber);
        setStatus(status != null ? status : MatchStatus.SCHEDULED);
        setScheduledTime(scheduledTime != null ? scheduledTime : Instant.now());
        setWinnerId(winnerId);
    }

    /**
     * Calculates tournament standing points earned by a participant in this match.
     *
     * @param participantId participant identifier
     * @return points earned (0 if uninvolved or match incomplete)
     */
    public abstract int calculatePoints(String participantId);

    /**
     * Returns the format label of this match (e.g., {@code KNOCKOUT}, {@code LEAGUE}, {@code BATTLE_ROYALE}).
     *
     * @return match format discriminator
     */
    @JsonIgnore
    public abstract String getMatchFormat();

    /**
     * Checks whether the given participant is scheduled in this match.
     *
     * @param participantId participant identifier
     * @return {@code true} if participating
     */
    @JsonIgnore
    public abstract boolean involvesParticipant(String participantId);

    /**
     * Returns an immutable list of all participant IDs participating in this match.
     *
     * @return participant IDs in this match
     */
    @JsonIgnore
    public abstract List<String> getParticipantIds();

    /**
     * Returns the unique match identifier.
     *
     * @return match id
     */
    public String getId() {
        return id;
    }

    /**
     * Sets and validates the unique match identifier.
     *
     * @param id non-blank match id
     */
    public final void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Match ID must not be blank.");
        }
        this.id = id.trim();
    }

    /**
     * Returns the parent tournament identifier.
     *
     * @return tournament id
     */
    public String getTournamentId() {
        return tournamentId;
    }

    /**
     * Sets and validates the parent tournament identifier.
     *
     * @param tournamentId non-blank tournament id
     */
    public final void setTournamentId(String tournamentId) {
        if (tournamentId == null || tournamentId.isBlank()) {
            throw new IllegalArgumentException("Tournament ID must not be blank.");
        }
        this.tournamentId = tournamentId.trim();
    }

    /**
     * Returns the 1-based round number.
     *
     * @return round number
     */
    public int getRoundNumber() {
        return roundNumber;
    }

    /**
     * Sets and validates the round number.
     *
     * @param roundNumber positive round number (>= 1)
     */
    public final void setRoundNumber(int roundNumber) {
        if (roundNumber < 1) {
            throw new IllegalArgumentException("Round number must be at least 1.");
        }
        this.roundNumber = roundNumber;
    }

    /**
     * Returns the current execution status of the match.
     *
     * @return match status
     */
    public MatchStatus getStatus() {
        return status;
    }

    /**
     * Sets and validates the match execution status.
     *
     * @param status non-null status
     */
    public final void setStatus(MatchStatus status) {
        this.status = Objects.requireNonNull(status, "Match status must not be null.");
    }

    /**
     * Returns the scheduled timestamp of the match.
     *
     * @return scheduled UTC instant
     */
    public Instant getScheduledTime() {
        return scheduledTime;
    }

    /**
     * Sets and validates the scheduled timestamp of the match.
     *
     * @param scheduledTime non-null scheduled instant
     */
    public final void setScheduledTime(Instant scheduledTime) {
        this.scheduledTime = Objects.requireNonNull(scheduledTime, "Scheduled time must not be null.");
    }

    /**
     * Returns the winning participant identifier if decided, or {@code null}.
     *
     * @return winner participant id or null
     */
    public String getWinnerId() {
        return winnerId;
    }

    /**
     * Sets the winner identifier (nullable when scheduled or drawn).
     *
     * @param winnerId winner participant id or null
     */
    public final void setWinnerId(String winnerId) {
        this.winnerId = (winnerId == null || winnerId.isBlank()) ? null : winnerId.trim();
    }
}
