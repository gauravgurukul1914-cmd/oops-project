package com.campus.esports.dto;

import java.util.List;
import java.util.Map;

/**
 * Export payload produced via the {@code Exportable} interface on {@code Tournament}.
 *
 * @param summary     formatted multi-line tournament report
 * @param data        structured key-value export data
 * @param leaderboard computed standings at export time
 */
public record TournamentExportResponse(
        String summary,
        Map<String, Object> data,
        List<LeaderboardEntryResponse> leaderboard) {
}
