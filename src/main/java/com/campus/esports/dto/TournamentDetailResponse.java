package com.campus.esports.dto;

import java.util.List;

/**
 * Aggregated tournament detail payload combining roster, matches, and live strategy standings.
 *
 * @param tournament   tournament summary
 * @param participants enrolled participants
 * @param matches      scheduled and completed matches
 * @param leaderboard  polymorphically computed live standings
 */
public record TournamentDetailResponse(
        TournamentResponse tournament,
        List<ParticipantResponse> participants,
        List<MatchResponse> matches,
        List<LeaderboardEntryResponse> leaderboard) {
}
