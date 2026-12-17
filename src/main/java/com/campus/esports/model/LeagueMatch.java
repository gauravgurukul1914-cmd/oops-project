package com.campus.esports.model;

import com.campus.esports.exception.InvalidMatchResultException;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Concrete {@link Match} for round-robin league play supporting win (3), draw (1), and loss (0) points.
 */
public class LeagueMatch extends Match {

    private String participantAId;
    private String participantBId;
    private int scoreA;
    private int scoreB;
    private boolean drawAllowed;

    /**
     * Default constructor required for Jackson deserialization.
     */
    protected LeagueMatch() {
        super();
    }

    /**
     * Creates and validates a league match fixture.
     *
     * @param id             unique match id
     * @param tournamentId   parent tournament id
     * @param roundNumber    league matchday / round number
     * @param status         match status
     * @param scheduledTime  scheduled start instant
     * @param winnerId       winner id (null for scheduled or drawn matches)
     * @param participantAId home/first competitor id
     * @param participantBId away/second competitor id
     * @param scoreA         score of participant A
     * @param scoreB         score of participant B
     * @param drawAllowed    whether tied scores are permitted
     */
    public LeagueMatch(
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
            boolean drawAllowed) {
        super(id, tournamentId, roundNumber, status, scheduledTime, winnerId);
        setParticipantAId(participantAId);
        setParticipantBId(participantBId);
        setScoreA(scoreA);
        setScoreB(scoreB);
        setDrawAllowed(drawAllowed);
    }

    /**
     * Records the league match score, validating non-negative values and draw permissions.
     *
     * @param scoreA non-negative score for participant A
     * @param scoreB non-negative score for participant B
     */
    public void recordResult(int scoreA, int scoreB) {
        if (scoreA < 0 || scoreB < 0) {
            throw new InvalidMatchResultException("League match scores cannot be negative.");
        }
        if (!drawAllowed && scoreA == scoreB) {
            throw new InvalidMatchResultException("Draws are not allowed for this league match.");
        }
        this.scoreA = scoreA;
        this.scoreB = scoreB;
        if (scoreA == scoreB) {
            setWinnerId(null);
        } else {
            setWinnerId(scoreA > scoreB ? participantAId : participantBId);
        }
        setStatus(MatchStatus.COMPLETED);
    }

    @Override
    public int calculatePoints(String participantId) {
        if (getStatus() != MatchStatus.COMPLETED || !involvesParticipant(participantId)) {
            return 0;
        }
        if (scoreA == scoreB) {
            return drawAllowed ? 1 : 0;
        }
        boolean isWinner = (Objects.equals(participantId, participantAId) && scoreA > scoreB)
                || (Objects.equals(participantId, participantBId) && scoreB > scoreA);
        return isWinner ? 3 : 0;
    }

    @Override
    public String getMatchFormat() {
        return "LEAGUE";
    }

    @Override
    public boolean involvesParticipant(String participantId) {
        return Objects.equals(participantAId, participantId)
                || Objects.equals(participantBId, participantId);
    }

    @Override
    public List<String> getParticipantIds() {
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
            throw new IllegalArgumentException("A participant cannot face themselves in a league match.");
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
     * Sets participant A's score.
     *
     * @param scoreA non-negative score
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
     * Sets participant B's score.
     *
     * @param scoreB non-negative score
     */
    public final void setScoreB(int scoreB) {
        if (scoreB < 0) {
            throw new IllegalArgumentException("Score B cannot be negative.");
        }
        this.scoreB = scoreB;
    }

    /**
     * Returns whether tied scores are allowed.
     *
     * @return {@code true} if draws yield 1 point each
     */
    public boolean isDrawAllowed() {
        return drawAllowed;
    }

    /**
     * Sets whether tied scores are permitted.
     *
     * @param drawAllowed draw allowance flag
     */
    public final void setDrawAllowed(boolean drawAllowed) {
        this.drawAllowed = drawAllowed;
    }
}
