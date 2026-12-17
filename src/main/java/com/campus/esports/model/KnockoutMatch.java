package com.campus.esports.model;

import com.campus.esports.exception.InvalidMatchResultException;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Concrete {@link Match} for single-elimination knockout series where ties are disallowed.
 */
public class KnockoutMatch extends Match {

    private String participantAId;
    private String participantBId;
    private int scoreA;
    private int scoreB;
    private int bestOf;

    /**
     * Default constructor required for Jackson deserialization.
     */
    protected KnockoutMatch() {
        super();
    }

    /**
     * Creates and validates a head-to-head knockout series match.
     *
     * @param id             unique match id
     * @param tournamentId   parent tournament id
     * @param roundNumber    bracket round number
     * @param status         match status
     * @param scheduledTime  scheduled start instant
     * @param winnerId       winner id if completed
     * @param participantAId first competitor id
     * @param participantBId second competitor id
     * @param scoreA         score of participant A
     * @param scoreB         score of participant B
     * @param bestOf         odd series length (e.g., 1, 3, 5)
     */
    public KnockoutMatch(
            String id,
            String tournamentId,
            int roundNumber,
            MatchStatus status,
            Instant scheduledTime,
            String winnerId,
            String participantAId,
            String participantBId,
            int scoreA,
            int scoreB,
            int bestOf) {
        super(id, tournamentId, roundNumber, status, scheduledTime, winnerId);
        setParticipantAId(participantAId);
        setParticipantBId(participantBId);
        setScoreA(scoreA);
        setScoreB(scoreB);
        setBestOf(bestOf);
    }

    /**
     * Records the final series score, enforces knockout tie-free rules, and determines the winner.
     *
     * @param scoreA non-negative score for participant A
     * @param scoreB non-negative score for participant B (must differ from scoreA)
     */
    public void recordResult(int scoreA, int scoreB) {
        if (participantAId == null || participantBId == null) {
            throw new InvalidMatchResultException("Both participants must be assigned before recording knockout scores.");
        }
        if (scoreA < 0 || scoreB < 0) {
            throw new InvalidMatchResultException("Match scores cannot be negative.");
        }
        if (scoreA == scoreB) {
            throw new InvalidMatchResultException("Knockout matches cannot end in a draw.");
        }
        this.scoreA = scoreA;
        this.scoreB = scoreB;
        setWinnerId(scoreA > scoreB ? participantAId : participantBId);
        setStatus(MatchStatus.COMPLETED);
    }

    @Override
    public int calculatePoints(String participantId) {
        if (getStatus() != MatchStatus.COMPLETED || participantId == null) {
            return 0;
        }
        return Objects.equals(getWinnerId(), participantId) ? 1 : 0;
    }

    @Override
    public String getMatchFormat() {
        return "KNOCKOUT";
    }

    @Override
    public boolean involvesParticipant(String participantId) {
        return Objects.equals(participantAId, participantId)
                || Objects.equals(participantBId, participantId);
    }

    @Override
    public List<String> getParticipantIds() {
        if (participantAId == null && participantBId == null) {
            return List.of();
        }
        if (participantBId == null) {
            return List.of(participantAId);
        }
        if (participantAId == null) {
            return List.of(participantBId);
        }
        return List.of(participantAId, participantBId);
    }

    /**
     * Returns participant A's id.
     *
     * @return participant A id
     */
    public String getParticipantAId() {
        return participantAId;
    }

    /**
     * Sets and validates participant A's id.
     *
     * @param participantAId non-blank participant id
     */
    public final void setParticipantAId(String participantAId) {
        if (participantAId == null || participantAId.isBlank()) {
            throw new IllegalArgumentException("Participant A ID must not be blank.");
        }
        this.participantAId = participantAId.trim();
    }

    /**
     * Returns participant B's id.
     *
     * @return participant B id
     */
    public String getParticipantBId() {
        return participantBId;
    }

    /**
     * Sets and validates participant B's id.
     *
     * @param participantBId non-blank participant id distinct from participant A
     */
    public final void setParticipantBId(String participantBId) {
        if (participantBId == null || participantBId.isBlank()) {
            throw new IllegalArgumentException("Participant B ID must not be blank.");
        }
        String trimmed = participantBId.trim();
        if (trimmed.equals(this.participantAId)) {
            throw new IllegalArgumentException("A participant cannot face themselves in a match.");
        }
        this.participantBId = trimmed;
    }

    /**
     * Returns participant A's score.
     *
     * @return score A
     */
    public int getScoreA() {
        return scoreA;
    }

    /**
     * Sets participant A's score (non-negative).
     *
     * @param scoreA non-negative integer
     */
    public final void setScoreA(int scoreA) {
        if (scoreA < 0) {
            throw new IllegalArgumentException("Score A cannot be negative.");
        }
        this.scoreA = scoreA;
    }

    /**
     * Returns participant B's score.
     *
     * @return score B
     */
    public int getScoreB() {
        return scoreB;
    }

    /**
     * Sets participant B's score (non-negative).
     *
     * @param scoreB non-negative integer
     */
    public final void setScoreB(int scoreB) {
        if (scoreB < 0) {
            throw new IllegalArgumentException("Score B cannot be negative.");
        }
        this.scoreB = scoreB;
    }

    /**
     * Returns the best-of series length.
     *
     * @return odd positive integer (e.g., 1, 3, 5)
     */
    public int getBestOf() {
        return bestOf;
    }

    /**
     * Sets and validates the best-of series length.
     *
     * @param bestOf odd positive integer >= 1
     */
    public final void setBestOf(int bestOf) {
        if (bestOf < 1 || bestOf % 2 == 0) {
            throw new IllegalArgumentException("bestOf must be an odd positive integer (1, 3, 5, ...).");
        }
        this.bestOf = bestOf;
    }
}
