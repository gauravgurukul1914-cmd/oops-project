package com.campus.esports.model;

import com.campus.esports.exception.InvalidMatchResultException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Concrete {@link Match} for multi-participant Battle Royale lobbies scored by placement rank and kills.
 * Uses defensive copying for placement and kill maps.
 */
public class BattleRoyaleMatch extends Match {

    private static final int[] PLACEMENT_POINTS = {12, 9, 7, 5, 4, 3, 2, 1};

    private String lobbyCode;
    private Map<String, Integer> placements = new LinkedHashMap<>();
    private Map<String, Integer> kills = new LinkedHashMap<>();

    /**
     * Default constructor required for Jackson deserialization.
     */
    protected BattleRoyaleMatch() {
        super();
    }

    /**
     * Creates and validates a Battle Royale lobby match.
     *
     * @param id            unique match id
     * @param tournamentId  parent tournament id
     * @param roundNumber   lobby/game number
     * @param status        match status
     * @param scheduledTime scheduled start time
     * @param winnerId      lobby winner (rank 1) id if completed
     * @param lobbyCode     unique game lobby code
     * @param placements    participantId -> placement rank (0 while scheduled, 1..N when completed)
     * @param kills         participantId -> elimination count
     */
    public BattleRoyaleMatch(
            String id,
            String tournamentId,
            int roundNumber,
            MatchStatus status,
            Instant scheduledTime,
            String winnerId,
            String lobbyCode,
            Map<String, Integer> placements,
            Map<String, Integer> kills) {
        super(id, tournamentId, roundNumber, status, scheduledTime, winnerId);
        setLobbyCode(lobbyCode);
        setPlacements(placements);
        setKills(kills);
    }

    /**
     * Records lobby placements and eliminations, validating unique ranks {@code 1..N} and non-negative kills.
     *
     * @param newPlacements map of participantId to finishing rank (1 is 1st place)
     * @param newKills      map of participantId to kill counts (>= 0)
     */
    public void recordResult(Map<String, Integer> newPlacements, Map<String, Integer> newKills) {
        if (newPlacements == null || newPlacements.isEmpty()) {
            throw new InvalidMatchResultException("Battle Royale placements must not be empty.");
        }
        int totalCompetitors = newPlacements.size();
        Set<Integer> seenRanks = new HashSet<>();
        String firstPlaceId = null;

        for (Map.Entry<String, Integer> entry : newPlacements.entrySet()) {
            String participantId = entry.getKey();
            Integer rank = entry.getValue();
            if (participantId == null || participantId.isBlank()) {
                throw new InvalidMatchResultException("Participant ID in placements must not be blank.");
            }
            if (rank == null || rank < 1 || rank > totalCompetitors) {
                throw new InvalidMatchResultException(
                        "Placement rank for " + participantId + " must be between 1 and " + totalCompetitors + ".");
            }
            if (!seenRanks.add(rank)) {
                throw new InvalidMatchResultException("Duplicate placement rank detected: #" + rank);
            }
            if (rank == 1) {
                firstPlaceId = participantId;
            }
        }

        Map<String, Integer> sanitizedKills = new LinkedHashMap<>();
        for (String participantId : newPlacements.keySet()) {
            int killCount = (newKills != null && newKills.containsKey(participantId))
                    ? newKills.get(participantId)
                    : 0;
            if (killCount < 0) {
                throw new InvalidMatchResultException(
                        "Kill count cannot be negative for participant " + participantId + ".");
            }
            sanitizedKills.put(participantId, killCount);
        }
        if (newKills != null) {
            for (Map.Entry<String, Integer> entry : newKills.entrySet()) {
                if (entry.getValue() == null || entry.getValue() < 0) {
                    throw new InvalidMatchResultException(
                            "Kill count cannot be null or negative for participant " + entry.getKey() + ".");
                }
                if (!newPlacements.containsKey(entry.getKey())) {
                    throw new InvalidMatchResultException(
                            "Kill entry references participant not in lobby placements: " + entry.getKey());
                }
            }
        }

        setPlacements(newPlacements);
        setKills(sanitizedKills);
        setWinnerId(firstPlaceId);
        setStatus(MatchStatus.COMPLETED);
    }

    @Override
    public int calculatePoints(String participantId) {
        if (getStatus() != MatchStatus.COMPLETED || participantId == null || !placements.containsKey(participantId)) {
            return 0;
        }
        int rank = placements.getOrDefault(participantId, 0);
        int placementPts = (rank >= 1 && rank <= PLACEMENT_POINTS.length) ? PLACEMENT_POINTS[rank - 1] : 0;
        int killPts = kills.getOrDefault(participantId, 0);
        return placementPts + killPts;
    }

    @Override
    public String getMatchFormat() {
        return "BATTLE_ROYALE";
    }

    @Override
    public boolean involvesParticipant(String participantId) {
        return participantId != null && (placements.containsKey(participantId) || kills.containsKey(participantId));
    }

    @Override
    public List<String> getParticipantIds() {
        return Collections.unmodifiableList(new ArrayList<>(placements.keySet()));
    }

    /**
     * Returns the lobby join code.
     *
     * @return lobby code
     */
    public String getLobbyCode() {
        return lobbyCode;
    }

    /**
     * Sets and validates the lobby join code.
     *
     * @param lobbyCode non-blank lobby identifier
     */
    public final void setLobbyCode(String lobbyCode) {
        if (lobbyCode == null || lobbyCode.isBlank()) {
            throw new IllegalArgumentException("Lobby code must not be blank.");
        }
        this.lobbyCode = lobbyCode.trim().toUpperCase();
    }

    /**
     * Returns an unmodifiable defensive copy of lobby placements.
     *
     * @return map of participantId -> placement rank
     */
    public Map<String, Integer> getPlacements() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(placements));
    }

    /**
     * Sets placements using a defensive copy and non-negative validation.
     *
     * @param placements map of participantId -> rank (0 allowed before match completion)
     */
    public final void setPlacements(Map<String, Integer> placements) {
        if (placements == null) {
            this.placements = new LinkedHashMap<>();
            return;
        }
        Map<String, Integer> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : placements.entrySet()) {
            if (entry.getKey() != null && !entry.getKey().isBlank()) {
                int rank = entry.getValue() != null ? entry.getValue() : 0;
                if (rank < 0) {
                    throw new IllegalArgumentException("Placement rank cannot be negative.");
                }
                copy.put(entry.getKey().trim(), rank);
            }
        }
        this.placements = copy;
    }

    /**
     * Returns an unmodifiable defensive copy of lobby eliminations.
     *
     * @return map of participantId -> kill count
     */
    public Map<String, Integer> getKills() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(kills));
    }

    /**
     * Sets kills using a defensive copy and non-negative validation.
     *
     * @param kills map of participantId -> kill count
     */
    public final void setKills(Map<String, Integer> kills) {
        if (kills == null) {
            this.kills = new LinkedHashMap<>();
            return;
        }
        Map<String, Integer> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : kills.entrySet()) {
            if (entry.getKey() != null && !entry.getKey().isBlank()) {
                int count = entry.getValue() != null ? entry.getValue() : 0;
                if (count < 0) {
                    throw new IllegalArgumentException("Kill count cannot be negative.");
                }
                copy.put(entry.getKey().trim(), count);
            }
        }
        this.kills = copy;
    }
}
