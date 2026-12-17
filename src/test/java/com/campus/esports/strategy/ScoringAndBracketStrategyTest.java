package com.campus.esports.strategy;

import com.campus.esports.exception.InsufficientParticipantsException;
import com.campus.esports.factory.StrategyFactory;
import com.campus.esports.model.BattleRoyaleMatch;
import com.campus.esports.model.KnockoutMatch;
import com.campus.esports.model.LeagueMatch;
import com.campus.esports.model.Match;
import com.campus.esports.model.MatchStatus;
import com.campus.esports.model.Participant;
import com.campus.esports.model.SoloPlayer;
import com.campus.esports.model.Tournament;
import com.campus.esports.model.TournamentFormat;
import com.campus.esports.model.TournamentStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoringAndBracketStrategyTest {

    private final KnockoutScoringStrategy knockoutScoring = new KnockoutScoringStrategy();
    private final LeagueScoringStrategy leagueScoring = new LeagueScoringStrategy();
    private final BattleRoyaleScoringStrategy brScoring = new BattleRoyaleScoringStrategy();
    private final SingleEliminationGenerator singleElimination = new SingleEliminationGenerator();
    private final RoundRobinGenerator roundRobin = new RoundRobinGenerator();
    private final BattleRoyaleLobbyGenerator brLobby = new BattleRoyaleLobbyGenerator();
    private final StrategyFactory factory = new StrategyFactory(
            knockoutScoring, leagueScoring, brScoring,
            singleElimination, roundRobin, brLobby);

    private List<Participant> samplePlayers(int count) {
        List<Participant> players = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            players.add(new SoloPlayer(
                    "P" + i, "Player " + i, "p" + i + "@campus.edu",
                    "CSE", Instant.now(), "Tag" + i, "CS00" + i, "Gold"));
        }
        return players;
    }

    @Test
    void strategyFactoryResolvesAllFormats() {
        assertInstanceOf(KnockoutScoringStrategy.class, factory.getScoringStrategy(TournamentFormat.KNOCKOUT));
        assertInstanceOf(LeagueScoringStrategy.class, factory.getScoringStrategy(TournamentFormat.LEAGUE));
        assertInstanceOf(BattleRoyaleScoringStrategy.class, factory.getScoringStrategy(TournamentFormat.BATTLE_ROYALE));

        assertInstanceOf(SingleEliminationGenerator.class, factory.getBracketGenerator(TournamentFormat.KNOCKOUT));
        assertInstanceOf(RoundRobinGenerator.class, factory.getBracketGenerator(TournamentFormat.LEAGUE));
        assertInstanceOf(BattleRoyaleLobbyGenerator.class, factory.getBracketGenerator(TournamentFormat.BATTLE_ROYALE));
    }

    @Test
    void knockoutScoringRanksChampionFirstAndRunnerUpSecond() {
        List<Participant> players = samplePlayers(4);
        KnockoutMatch r1a = new KnockoutMatch("M1", "T1", 1, MatchStatus.COMPLETED, Instant.now(),
                "P1", "P1", "P2", 2, 0, 3);
        KnockoutMatch r1b = new KnockoutMatch("M2", "T1", 1, MatchStatus.COMPLETED, Instant.now(),
                "P3", "P3", "P4", 2, 1, 3);
        KnockoutMatch fin = new KnockoutMatch("M3", "T1", 2, MatchStatus.COMPLETED, Instant.now(),
                "P1", "P1", "P3", 3, 1, 5);

        Map<String, Integer> standings = knockoutScoring.computeStandings(List.of(r1a, r1b, fin), players);
        List<String> order = new ArrayList<>(standings.keySet());

        assertEquals("P1", order.get(0));
        assertEquals(2, standings.get("P1"));
        assertEquals("P3", order.get(1));
        assertEquals(1, standings.get("P3"));
    }

    @Test
    void leagueScoringAppliesWinDrawLossAndScoreDifferentialTieBreaker() {
        List<Participant> players = samplePlayers(3);
        LeagueMatch m1 = new LeagueMatch("L1", "T2", 1, MatchStatus.COMPLETED, Instant.now(),
                "P1", "P1", "P3", 4, 0, true);
        LeagueMatch m2 = new LeagueMatch("L2", "T2", 2, MatchStatus.COMPLETED, Instant.now(),
                "P2", "P2", "P3", 2, 1, true);
        LeagueMatch m3 = new LeagueMatch("L3", "T2", 3, MatchStatus.COMPLETED, Instant.now(),
                null, "P1", "P2", 1, 1, true);

        Map<String, Integer> standings = leagueScoring.computeStandings(List.of(m1, m2, m3), players);
        List<String> order = new ArrayList<>(standings.keySet());

        // P1 and P2 both have 4 points (1W 1D), but P1 has +4 goal diff vs P2's +1
        assertEquals(List.of("P1", "P2", "P3"), order);
        assertEquals(4, standings.get("P1"));
        assertEquals(4, standings.get("P2"));
        assertEquals(0, standings.get("P3"));
    }

    @Test
    void battleRoyaleScoringCombinesPlacementAndKillsAcrossLobbies() {
        List<Participant> players = samplePlayers(3);
        BattleRoyaleMatch g1 = new BattleRoyaleMatch("B1", "T3", 1, MatchStatus.COMPLETED, Instant.now(),
                "P1", "BR-1", Map.of("P1", 1, "P2", 2, "P3", 3), Map.of("P1", 5, "P2", 4, "P3", 1));
        BattleRoyaleMatch g2 = new BattleRoyaleMatch("B2", "T3", 2, MatchStatus.COMPLETED, Instant.now(),
                "P2", "BR-2", Map.of("P2", 1, "P1", 2, "P3", 3), Map.of("P2", 7, "P1", 3, "P3", 2));

        Map<String, Integer> standings = brScoring.computeStandings(List.of(g1, g2), players);
        List<String> order = new ArrayList<>(standings.keySet());

        // P2: (9+4) + (12+7) = 32; P1: (12+5) + (9+3) = 29; P3: (7+1) + (7+2) = 17
        assertEquals(List.of("P2", "P1", "P3"), order);
        assertEquals(32, standings.get("P2"));
        assertEquals(29, standings.get("P1"));
        assertEquals(17, standings.get("P3"));
    }

    @Test
    void bracketGeneratorsCreateValidSchedulesAndEnforceMinimumParticipants() {
        Tournament tKo = new Tournament("T1", "KO", "Val", TournamentFormat.KNOCKOUT, 8,
                TournamentStatus.REGISTRATION_OPEN, 0, 100, List.of(), List.of());
        Tournament tLg = new Tournament("T2", "LG", "FIFA", TournamentFormat.LEAGUE, 8,
                TournamentStatus.REGISTRATION_OPEN, 0, 100, List.of(), List.of());
        Tournament tBr = new Tournament("T3", "BR", "Apex", TournamentFormat.BATTLE_ROYALE, 16,
                TournamentStatus.REGISTRATION_OPEN, 0, 100, List.of(), List.of());

        List<Participant> onePlayer = samplePlayers(1);
        assertThrows(InsufficientParticipantsException.class, () -> singleElimination.generateSchedule(tKo, onePlayer));
        assertThrows(InsufficientParticipantsException.class, () -> roundRobin.generateSchedule(tLg, onePlayer));
        assertThrows(InsufficientParticipantsException.class, () -> brLobby.generateSchedule(tBr, onePlayer));

        List<Participant> fivePlayers = samplePlayers(5);
        List<Match> koMatches = singleElimination.generateSchedule(tKo, fivePlayers);
        assertEquals(1, koMatches.size()); // 5 - 4 = 1 play-in match, 3 top seeds get Round 1 byes

        List<Participant> fourPlayers = samplePlayers(4);
        List<Match> rrMatches = roundRobin.generateSchedule(tLg, fourPlayers);
        assertEquals(6, rrMatches.size()); // 4 * 3 / 2 = 6 pairings
        Set<Set<String>> pairings = new HashSet<>();
        for (Match match : rrMatches) {
            assertTrue(pairings.add(Set.copyOf(match.getParticipantIds())));
        }

        List<Match> brMatches = brLobby.generateSchedule(tBr, fourPlayers);
        assertEquals(2, brMatches.size());
        assertEquals(4, brMatches.get(0).getParticipantIds().size());
    }
}
