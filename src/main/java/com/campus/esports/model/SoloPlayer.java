package com.campus.esports.model;

import java.time.Instant;
import java.util.regex.Pattern;

/**
 * Concrete {@link Participant} representing an individual student competitor.
 */
public class SoloPlayer extends Participant {

    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^[A-Za-z0-9-]{3,24}$");

    private String gamerTag;
    private String studentId;
    private String rankTier;

    /**
     * Default constructor required for Jackson deserialization.
     */
    protected SoloPlayer() {
        super();
    }

    /**
     * Creates and validates a solo competitor.
     *
     * @param id           unique participant id
     * @param name         student full name
     * @param contactEmail student email address
     * @param department   academic department
     * @param registeredAt registration timestamp
     * @param gamerTag     in-game handle
     * @param studentId    campus roll number or student id
     * @param rankTier     competitive skill tier
     */
    public SoloPlayer(
            String id,
            String name,
            String contactEmail,
            String department,
            Instant registeredAt,
            String gamerTag,
            String studentId,
            String rankTier) {
        super(id, name, contactEmail, department, registeredAt);
        setGamerTag(gamerTag);
        setStudentId(studentId);
        setRankTier(rankTier);
    }

    @Override
    public String getParticipantType() {
        return "SOLO";
    }

    @Override
    public int getRosterSize() {
        return 1;
    }

    @Override
    public void validateEligibility() {
        requireNonBlank(gamerTag, "SoloPlayer gamerTag is required for tournament eligibility.");
        requireNonBlank(rankTier, "SoloPlayer rankTier is required for tournament eligibility.");
        if (studentId == null || !STUDENT_ID_PATTERN.matcher(studentId).matches()) {
            throw new IllegalArgumentException(
                    "SoloPlayer studentId must be 3-24 alphanumeric/hyphen characters: " + studentId);
        }
    }

    /**
     * Returns the player's in-game handle.
     *
     * @return gamer tag
     */
    public String getGamerTag() {
        return gamerTag;
    }

    /**
     * Sets and validates the player's in-game handle.
     *
     * @param gamerTag non-blank gamer tag
     */
    public final void setGamerTag(String gamerTag) {
        this.gamerTag = requireNonBlank(gamerTag, "Gamer tag must not be blank.");
    }

    /**
     * Returns the campus student identifier.
     *
     * @return student id
     */
    public String getStudentId() {
        return studentId;
    }

    /**
     * Sets and validates the campus student identifier.
     *
     * @param studentId valid student id (3-24 alphanumeric/hyphen characters)
     */
    public final void setStudentId(String studentId) {
        String trimmed = requireNonBlank(studentId, "Student ID must not be blank.");
        if (!STUDENT_ID_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Student ID must be 3-24 alphanumeric or hyphen characters: " + studentId);
        }
        this.studentId = trimmed;
    }

    /**
     * Returns the player's rank tier.
     *
     * @return rank tier label
     */
    public String getRankTier() {
        return rankTier;
    }

    /**
     * Sets and validates the player's rank tier.
     *
     * @param rankTier non-blank rank tier
     */
    public final void setRankTier(String rankTier) {
        this.rankTier = requireNonBlank(rankTier, "Rank tier must not be blank.");
    }
}
