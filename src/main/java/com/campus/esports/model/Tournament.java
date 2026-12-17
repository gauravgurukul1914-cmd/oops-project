package com.campus.esports.model;

import com.campus.esports.exception.DuplicateRegistrationException;
import com.campus.esports.exception.TournamentFullException;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Aggregate domain root representing a campus esports tournament.
 * Implements {@link Exportable} and enforces capacity, duplicate enrollment, and encapsulation rules.
 */
public class Tournament implements Exportable {

    private String id;
    private String title;
    private String gameTitle;
    private TournamentFormat formatType;
    private int maxParticipants;
    private TournamentStatus status;
    private double registrationFee;
    private double prizePool;
    private List<String> participantIds = new ArrayList<>();
    private List<String> matchIds = new ArrayList<>();

    /**
     * Default constructor required for Jackson deserialization.
     */
    protected Tournament() {
    }

    /**
     * Creates and validates a tournament aggregate.
     *
     * @param id              unique tournament identifier
     * @param title           tournament display title
     * @param gameTitle       esports title (e.g., Valorant, EA FC 25)
     * @param formatType      tournament format enum
     * @param maxParticipants slot capacity (2..128)
     * @param status          lifecycle status
     * @param registrationFee entry fee (>= 0)
     * @param prizePool       total prize pool (>= 0)
     * @param participantIds  initial enrolled participant IDs
     * @param matchIds        initial match IDs
     */
    public Tournament(
            String id,
            String title,
            String gameTitle,
            TournamentFormat formatType,
            int maxParticipants,
            TournamentStatus status,
            double registrationFee,
            double prizePool,
            List<String> participantIds,
            List<String> matchIds) {
        setId(id);
        setTitle(title);
        setGameTitle(gameTitle);
        setFormatType(formatType);
        setMaxParticipants(maxParticipants);
        setStatus(status != null ? status : TournamentStatus.REGISTRATION_OPEN);
        setRegistrationFee(registrationFee);
        setPrizePool(prizePool);
        setParticipantIds(participantIds);
        setMatchIds(matchIds);
    }

    /**
     * Enrolls a participant into this tournament while enforcing status, duplicate, and capacity constraints.
     *
     * @param participantId participant identifier
     */
    public void enrollParticipant(String participantId) {
        if (participantId == null || participantId.isBlank()) {
            throw new IllegalArgumentException("Participant ID must not be blank.");
        }
        String trimmed = participantId.trim();
        if (status == TournamentStatus.ARCHIVED || status == TournamentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot enroll participants into a " + status + " tournament.");
        }
        if (participantIds.contains(trimmed)) {
            throw new DuplicateRegistrationException(
                    "Participant '" + trimmed + "' is already registered in tournament '" + title + "'.");
        }
        if (participantIds.size() >= maxParticipants) {
            throw new TournamentFullException(
                    "Tournament '" + title + "' has reached maximum capacity (" + maxParticipants + ").");
        }
        participantIds.add(trimmed);
    }

    /**
     * Removes a participant from the tournament roster if present.
     *
     * @param participantId participant identifier
     */
    public void removeParticipant(String participantId) {
        if (participantId != null) {
            participantIds.remove(participantId.trim());
        }
    }

    /**
     * Appends a match ID to the tournament schedule list if not already present.
     *
     * @param matchId generated match identifier
     */
    public void addMatchId(String matchId) {
        if (matchId == null || matchId.isBlank()) {
            throw new IllegalArgumentException("Match ID must not be blank.");
        }
        String trimmed = matchId.trim();
        if (!matchIds.contains(trimmed)) {
            matchIds.add(trimmed);
        }
    }

    /**
     * Replaces all scheduled match IDs with a defensive copy of the supplied list.
     *
     * @param newMatchIds list of match IDs
     */
    public void replaceMatchIds(List<String> newMatchIds) {
        setMatchIds(newMatchIds);
    }

    /**
     * Indicates whether the tournament has reached its slot capacity.
     *
     * @return {@code true} if enrolled count >= maxParticipants
     */
    @JsonIgnore
    public boolean isFull() {
        return participantIds.size() >= maxParticipants;
    }

    @Override
    public String exportSummary() {
        return String.format(
                "Tournament [%s] %s (%s)%n"
                        + "Format: %s | Status: %s%n"
                        + "Participants: %d / %d | Matches: %d%n"
                        + "Entry Fee: $%.2f | Prize Pool: $%.2f",
                id,
                title,
                gameTitle,
                formatType,
                status,
                participantIds.size(),
                maxParticipants,
                matchIds.size(),
                registrationFee,
                prizePool);
    }

    @Override
    public Map<String, Object> exportStructuredData() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("title", title);
        data.put("gameTitle", gameTitle);
        data.put("formatType", formatType.name());
        data.put("status", status.name());
        data.put("maxParticipants", maxParticipants);
        data.put("enrolledCount", participantIds.size());
        data.put("registrationFee", registrationFee);
        data.put("prizePool", prizePool);
        data.put("participantIds", getParticipantIds());
        data.put("matchIds", getMatchIds());
        return Collections.unmodifiableMap(data);
    }

    /**
     * Returns the unique tournament identifier.
     *
     * @return tournament id
     */
    public String getId() {
        return id;
    }

    /**
     * Sets and validates the tournament identifier.
     *
     * @param id non-blank tournament id
     */
    public final void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Tournament ID must not be blank.");
        }
        this.id = id.trim();
    }

    /**
     * Returns the tournament display title.
     *
     * @return tournament title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets and validates the tournament display title.
     *
     * @param title non-blank title
     */
    public final void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Tournament title must not be blank.");
        }
        this.title = title.trim();
    }

    /**
     * Returns the esports game title.
     *
     * @return game title
     */
    public String getGameTitle() {
        return gameTitle;
    }

    /**
     * Sets and validates the esports game title.
     *
     * @param gameTitle non-blank game name
     */
    public final void setGameTitle(String gameTitle) {
        if (gameTitle == null || gameTitle.isBlank()) {
            throw new IllegalArgumentException("Game title must not be blank.");
        }
        this.gameTitle = gameTitle.trim();
    }

    /**
     * Returns the tournament format.
     *
     * @return format enum
     */
    public TournamentFormat getFormatType() {
        return formatType;
    }

    /**
     * Sets and validates the tournament format.
     *
     * @param formatType non-null format enum
     */
    public final void setFormatType(TournamentFormat formatType) {
        this.formatType = Objects.requireNonNull(formatType, "Tournament format must not be null.");
    }

    /**
     * Returns the maximum participant slot capacity.
     *
     * @return max participant count
     */
    public int getMaxParticipants() {
        return maxParticipants;
    }

    /**
     * Sets and validates maximum participant capacity.
     *
     * @param maxParticipants value between 2 and 128
     */
    public final void setMaxParticipants(int maxParticipants) {
        if (maxParticipants < 2 || maxParticipants > 128) {
            throw new IllegalArgumentException("maxParticipants must be between 2 and 128.");
        }
        if (this.participantIds != null && this.participantIds.size() > maxParticipants) {
            throw new IllegalArgumentException("maxParticipants cannot be less than currently enrolled count.");
        }
        this.maxParticipants = maxParticipants;
    }

    /**
     * Returns the current tournament lifecycle status.
     *
     * @return tournament status
     */
    public TournamentStatus getStatus() {
        return status;
    }

    /**
     * Sets and validates the tournament lifecycle status.
     *
     * @param status non-null status
     */
    public final void setStatus(TournamentStatus status) {
        this.status = Objects.requireNonNull(status, "Tournament status must not be null.");
    }

    /**
     * Returns the registration fee.
     *
     * @return non-negative fee
     */
    public double getRegistrationFee() {
        return registrationFee;
    }

    /**
     * Sets and validates the registration fee.
     *
     * @param registrationFee non-negative amount
     */
    public final void setRegistrationFee(double registrationFee) {
        if (registrationFee < 0 || Double.isNaN(registrationFee)) {
            throw new IllegalArgumentException("Registration fee cannot be negative.");
        }
        this.registrationFee = registrationFee;
    }

    /**
     * Returns the total prize pool.
     *
     * @return non-negative prize pool
     */
    public double getPrizePool() {
        return prizePool;
    }

    /**
     * Sets and validates the total prize pool.
     *
     * @param prizePool non-negative prize amount
     */
    public final void setPrizePool(double prizePool) {
        if (prizePool < 0 || Double.isNaN(prizePool)) {
            throw new IllegalArgumentException("Prize pool cannot be negative.");
        }
        this.prizePool = prizePool;
    }

    /**
     * Returns an unmodifiable defensive copy of enrolled participant IDs.
     *
     * @return immutable list of participant IDs
     */
    public List<String> getParticipantIds() {
        return Collections.unmodifiableList(new ArrayList<>(participantIds));
    }

    /**
     * Sets enrolled participant IDs via defensive copying.
     *
     * @param participantIds list of participant IDs
     */
    public final void setParticipantIds(List<String> participantIds) {
        if (participantIds == null) {
            this.participantIds = new ArrayList<>();
            return;
        }
        List<String> cleaned = new ArrayList<>();
        for (String pid : participantIds) {
            if (pid != null && !pid.isBlank() && !cleaned.contains(pid.trim())) {
                cleaned.add(pid.trim());
            }
        }
        if (this.maxParticipants > 0 && cleaned.size() > this.maxParticipants) {
            throw new TournamentFullException(
                    "Participant count (" + cleaned.size() + ") exceeds capacity (" + this.maxParticipants + ").");
        }
        this.participantIds = cleaned;
    }

    /**
     * Returns an unmodifiable defensive copy of scheduled match IDs.
     *
     * @return immutable list of match IDs
     */
    public List<String> getMatchIds() {
        return Collections.unmodifiableList(new ArrayList<>(matchIds));
    }

    /**
     * Sets scheduled match IDs via defensive copying.
     *
     * @param matchIds list of match IDs
     */
    public final void setMatchIds(List<String> matchIds) {
        if (matchIds == null) {
            this.matchIds = new ArrayList<>();
            return;
        }
        List<String> cleaned = new ArrayList<>();
        for (String mid : matchIds) {
            if (mid != null && !mid.isBlank() && !cleaned.contains(mid.trim())) {
                cleaned.add(mid.trim());
            }
        }
        this.matchIds = cleaned;
    }
}
