package com.campus.esports.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Concrete {@link Participant} representing a multi-player campus esports squad.
 * Uses defensive copying on member rosters to preserve encapsulation.
 */
public class Squad extends Participant {

    private String teamTag;
    private String captainName;
    private List<String> memberNames = new ArrayList<>();
    private int maxSize;

    /**
     * Default constructor required for Jackson deserialization.
     */
    protected Squad() {
        super();
    }

    /**
     * Creates and validates a multi-player squad.
     *
     * @param id           unique participant id
     * @param name         squad display name
     * @param contactEmail captain or team email address
     * @param department   primary academic department
     * @param registeredAt registration timestamp
     * @param teamTag      short clan/team tag (2-10 characters)
     * @param captainName  designated team captain name
     * @param memberNames  list of member names/tags
     * @param maxSize      maximum allowed roster size
     */
    public Squad(
            String id,
            String name,
            String contactEmail,
            String department,
            Instant registeredAt,
            String teamTag,
            String captainName,
            List<String> memberNames,
            int maxSize) {
        super(id, name, contactEmail, department, registeredAt);
        setTeamTag(teamTag);
        setCaptainName(captainName);
        setMaxSize(maxSize);
        setMemberNames(memberNames);
    }

    @Override
    public String getParticipantType() {
        return "SQUAD";
    }

    @Override
    public int getRosterSize() {
        return memberNames.size();
    }

    @Override
    public void validateEligibility() {
        requireNonBlank(teamTag, "Squad teamTag is required.");
        requireNonBlank(captainName, "Squad captainName is required.");
        if (memberNames.size() < 2) {
            throw new IllegalArgumentException("Squad must contain at least 2 members.");
        }
        if (memberNames.size() > maxSize) {
            throw new IllegalArgumentException(
                    "Squad roster size (" + memberNames.size() + ") exceeds maxSize (" + maxSize + ").");
        }
    }

    /**
     * Returns the short team tag.
     *
     * @return team tag
     */
    public String getTeamTag() {
        return teamTag;
    }

    /**
     * Sets and validates the short team tag.
     *
     * @param teamTag non-blank tag between 2 and 10 characters
     */
    public final void setTeamTag(String teamTag) {
        String trimmed = requireNonBlank(teamTag, "Team tag must not be blank.");
        if (trimmed.length() < 2 || trimmed.length() > 10) {
            throw new IllegalArgumentException("Team tag must be between 2 and 10 characters.");
        }
        this.teamTag = trimmed.toUpperCase();
    }

    /**
     * Returns the squad captain name.
     *
     * @return captain name
     */
    public String getCaptainName() {
        return captainName;
    }

    /**
     * Sets and validates the squad captain name.
     *
     * @param captainName non-blank captain name
     */
    public final void setCaptainName(String captainName) {
        this.captainName = requireNonBlank(captainName, "Captain name must not be blank.");
    }

    /**
     * Returns an unmodifiable defensive copy of the squad member names.
     *
     * @return immutable list of member names
     */
    public List<String> getMemberNames() {
        return Collections.unmodifiableList(new ArrayList<>(memberNames));
    }

    /**
     * Sets and validates the squad member roster using defensive copying.
     *
     * @param memberNames list containing between 2 and {@code maxSize} non-blank names
     */
    public final void setMemberNames(List<String> memberNames) {
        if (memberNames == null) {
            throw new IllegalArgumentException("Squad memberNames list must not be null.");
        }
        List<String> cleaned = new ArrayList<>();
        for (String member : memberNames) {
            if (member != null && !member.isBlank()) {
                cleaned.add(member.trim());
            }
        }
        if (cleaned.size() < 2) {
            throw new IllegalArgumentException("Squad must include at least 2 valid members.");
        }
        if (this.maxSize > 0 && cleaned.size() > this.maxSize) {
            throw new IllegalArgumentException(
                    "Squad member count (" + cleaned.size() + ") exceeds maxSize (" + this.maxSize + ").");
        }
        this.memberNames = cleaned;
    }

    /**
     * Returns the maximum permitted squad size.
     *
     * @return max roster size
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Sets and validates the maximum permitted squad size.
     *
     * @param maxSize value between 2 and 12
     */
    public final void setMaxSize(int maxSize) {
        if (maxSize < 2 || maxSize > 12) {
            throw new IllegalArgumentException("Squad maxSize must be between 2 and 12.");
        }
        if (this.memberNames != null && this.memberNames.size() > maxSize) {
            throw new IllegalArgumentException(
                    "maxSize (" + maxSize + ") cannot be smaller than current roster (" + this.memberNames.size() + ").");
        }
        this.maxSize = maxSize;
    }
}
