package com.campus.esports.dto;

import java.util.List;
import java.util.Map;

/**
 * Live OOP Architecture Explorer summary exposing polymorphic runtime counts
 * across {@code Participant}, {@code Match}, {@code ScoringStrategy}, and {@code BracketGenerator}.
 *
 * @param soloPlayerCount        count of {@code SoloPlayer} instances
 * @param squadCount             count of {@code Squad} instances
 * @param knockoutMatchCount     count of {@code KnockoutMatch} instances
 * @param leagueMatchCount       count of {@code LeagueMatch} instances
 * @param battleRoyaleMatchCount count of {@code BattleRoyaleMatch} instances
 * @param totalTournaments       total tournaments count
 * @param tournamentsByFormat    tournament counts keyed by {@code TournamentFormat}
 * @param activeStrategies       registered {@code ScoringStrategy} implementation names
 * @param activeGenerators       registered {@code BracketGenerator} implementation names
 */
public record ArchitectureMetricsResponse(
        long soloPlayerCount,
        long squadCount,
        long knockoutMatchCount,
        long leagueMatchCount,
        long battleRoyaleMatchCount,
        long totalTournaments,
        Map<String, Long> tournamentsByFormat,
        List<String> activeStrategies,
        List<String> activeGenerators) {
}
