package com.campus.esports.dto;

/**
 * Ranked row in a tournament leaderboard computed via {@code ScoringStrategy}.
 *
 * @param rank            1-based position in standings
 * @param participantId   participant identifier
 * @param participantName display name
 * @param participantType {@code SOLO} or {@code SQUAD}
 * @param tagOrHandle     gamer tag or squad tag
 * @param points          strategy-computed total score
 * @param played          completed matches played
 * @param wins            wins (or 1st-place finishes in Battle Royale)
 * @param draws           draws (League format)
 * @param losses          losses
 * @param scoreDiff       score differential (League/Knockout)
 * @param totalKills      cumulative eliminations (Battle Royale)
 */
public record LeaderboardEntryResponse(
        int rank,
        String participantId,
        String participantName,
        String participantType,
        String tagOrHandle,
        int points,
        int played,
        int wins,
        int draws,
        int losses,
        int scoreDiff,
        int totalKills) {
}
