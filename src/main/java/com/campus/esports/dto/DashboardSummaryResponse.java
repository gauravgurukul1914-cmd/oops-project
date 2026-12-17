package com.campus.esports.dto;

/**
 * Live dashboard KPI summary aggregated across repositories.
 *
 * @param activeTournaments count of non-archived, non-completed tournaments
 * @param totalTournaments  total tournaments stored
 * @param totalParticipants total registered participants
 * @param soloPlayers       count of {@code SoloPlayer} instances
 * @param squads            count of {@code Squad} instances
 * @param completedMatches  count of {@code COMPLETED} matches
 * @param totalMatches      total matches stored
 * @param totalPrizePool    sum of prize pools across non-archived tournaments
 */
public record DashboardSummaryResponse(
        long activeTournaments,
        long totalTournaments,
        long totalParticipants,
        long soloPlayers,
        long squads,
        long completedMatches,
        long totalMatches,
        double totalPrizePool) {
}
