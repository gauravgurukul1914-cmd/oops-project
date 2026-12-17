package com.campus.esports.dto;

import com.campus.esports.model.BattleRoyaleMatch;
import com.campus.esports.model.KnockoutMatch;
import com.campus.esports.model.LeagueMatch;
import com.campus.esports.model.Match;
import com.campus.esports.model.MatchStatus;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Unified API response projection for polymorphic {@link Match} entities.
 *
 * @param id               match identifier
 * @param tournamentId     parent tournament identifier
 * @param tournamentTitle  parent tournament display title
 * @param matchType        {@code KNOCKOUT}, {@code LEAGUE}, or {@code BATTLE_ROYALE}
 * @param roundNumber      1-based round or lobby number
 * @param status           current match status
 * @param scheduledTime    scheduled start timestamp
 * @param winnerId         winner participant id (nullable)
 * @param winnerName       winner display name (nullable)
 * @param participantAId   participant A id (Knockout/League)
 * @param participantAName participant A display name
 * @param participantBId   participant B id (Knockout/League)
 * @param participantBName participant B display name
 * @param scoreA           score A (Knockout/League)
 * @param scoreB           score B (Knockout/League)
 * @param bestOf           series length (Knockout)
 * @param drawAllowed      draw flag (League)
 * @param lobbyCode        lobby code (Battle Royale)
 * @param placements       participantId -> placement rank (Battle Royale)
 * @param kills            participantId -> kill count (Battle Royale)
 * @param participantNames lookup map from participantId -> display name
 */
public record MatchResponse(
        String id,
        String tournamentId,
        String tournamentTitle,
        String matchType,
        int roundNumber,
        MatchStatus status,
        Instant scheduledTime,
        String winnerId,
        String winnerName,
        String participantAId,
        String participantAName,
        String participantBId,
        String participantBName,
        Integer scoreA,
        Integer scoreB,
        Integer bestOf,
        Boolean drawAllowed,
        String lobbyCode,
        Map<String, Integer> placements,
        Map<String, Integer> kills,
        Map<String, String> participantNames) {

    /**
     * Converts a polymorphic {@link Match} entity into a {@link MatchResponse} DTO with resolved display names.
     *
     * @param match           domain match entity
     * @param tournamentTitle parent tournament title
     * @param nameLookup      participantId -> participant display name lookup
     * @return API match DTO
     */
    public static MatchResponse from(Match match, String tournamentTitle, Map<String, String> nameLookup) {
        String winnerName = match.getWinnerId() != null ? nameLookup.get(match.getWinnerId()) : null;
        Map<String, String> matchParticipantNames = new LinkedHashMap<>();
        for (String pid : match.getParticipantIds()) {
            matchParticipantNames.put(pid, nameLookup.getOrDefault(pid, pid));
        }

        return switch (match) {
            case KnockoutMatch ko -> new MatchResponse(
                    ko.getId(),
                    ko.getTournamentId(),
                    tournamentTitle,
                    ko.getMatchFormat(),
                    ko.getRoundNumber(),
                    ko.getStatus(),
                    ko.getScheduledTime(),
                    ko.getWinnerId(),
                    winnerName,
                    ko.getParticipantAId(),
                    nameLookup.getOrDefault(ko.getParticipantAId(), ko.getParticipantAId()),
                    ko.getParticipantBId(),
                    nameLookup.getOrDefault(ko.getParticipantBId(), ko.getParticipantBId()),
                    ko.getScoreA(),
                    ko.getScoreB(),
                    ko.getBestOf(),
                    false,
                    null,
                    Map.of(),
                    Map.of(),
                    Map.copyOf(matchParticipantNames));
            case LeagueMatch lm -> new MatchResponse(
                    lm.getId(),
                    lm.getTournamentId(),
                    tournamentTitle,
                    lm.getMatchFormat(),
                    lm.getRoundNumber(),
                    lm.getStatus(),
                    lm.getScheduledTime(),
                    lm.getWinnerId(),
                    winnerName,
                    lm.getParticipantAId(),
                    nameLookup.getOrDefault(lm.getParticipantAId(), lm.getParticipantAId()),
                    lm.getParticipantBId(),
                    nameLookup.getOrDefault(lm.getParticipantBId(), lm.getParticipantBId()),
                    lm.getScoreA(),
                    lm.getScoreB(),
                    null,
                    lm.isDrawAllowed(),
                    null,
                    Map.of(),
                    Map.of(),
                    Map.copyOf(matchParticipantNames));
            case BattleRoyaleMatch br -> new MatchResponse(
                    br.getId(),
                    br.getTournamentId(),
                    tournamentTitle,
                    br.getMatchFormat(),
                    br.getRoundNumber(),
                    br.getStatus(),
                    br.getScheduledTime(),
                    br.getWinnerId(),
                    winnerName,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    br.getLobbyCode(),
                    br.getPlacements(),
                    br.getKills(),
                    Map.copyOf(matchParticipantNames));
            default -> throw new IllegalStateException("Unsupported Match subtype: " + match.getClass());
        };
    }
}
