package com.campus.esports.service;

import com.campus.esports.config.StorageProperties;
import com.campus.esports.dto.CreateTournamentRequest;
import com.campus.esports.dto.LeaderboardEntryResponse;
import com.campus.esports.dto.MatchResponse;
import com.campus.esports.dto.ParticipantResponse;
import com.campus.esports.dto.RecordMatchResultRequest;
import com.campus.esports.dto.RegisterSoloPlayerRequest;
import com.campus.esports.dto.RegisterSquadRequest;
import com.campus.esports.dto.TournamentExportResponse;
import com.campus.esports.dto.TournamentResponse;
import com.campus.esports.exception.DuplicateRegistrationException;
import com.campus.esports.exception.TournamentFullException;
import com.campus.esports.factory.StrategyFactory;
import com.campus.esports.model.MatchStatus;
import com.campus.esports.model.TournamentFormat;
import com.campus.esports.model.TournamentStatus;
import com.campus.esports.repository.JsonDataStore;
import com.campus.esports.repository.JsonMatchRepository;
import com.campus.esports.repository.JsonParticipantRepository;
import com.campus.esports.repository.JsonTournamentRepository;
import com.campus.esports.strategy.BattleRoyaleLobbyGenerator;
import com.campus.esports.strategy.BattleRoyaleScoringStrategy;
import com.campus.esports.strategy.KnockoutScoringStrategy;
import com.campus.esports.strategy.LeagueScoringStrategy;
import com.campus.esports.strategy.RoundRobinGenerator;
import com.campus.esports.strategy.SingleEliminationGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TournamentServiceTest {

    @TempDir
    Path tempDir;

    private ParticipantService participantService;
    private TournamentService tournamentService;
    private MatchService matchService;

    @BeforeEach
    void setUp() {
        StorageProperties props = new StorageProperties();
        props.setFile(tempDir.resolve("service-test.json").toString());
        JsonDataStore dataStore = new JsonDataStore(props);
        JsonTournamentRepository tournamentRepo = new JsonTournamentRepository(dataStore);
        JsonParticipantRepository participantRepo = new JsonParticipantRepository(dataStore);
        JsonMatchRepository matchRepo = new JsonMatchRepository(dataStore);

        StrategyFactory factory = new StrategyFactory(
                new KnockoutScoringStrategy(),
                new LeagueScoringStrategy(),
                new BattleRoyaleScoringStrategy(),
                new SingleEliminationGenerator(),
                new RoundRobinGenerator(),
                new BattleRoyaleLobbyGenerator());

        participantService = new ParticipantService(participantRepo, tournamentRepo);
        tournamentService = new TournamentService(
                tournamentRepo, participantRepo, matchRepo, factory, participantService);
        matchService = new MatchService(matchRepo, tournamentRepo, participantService);
    }

    @Test
    void knockoutLifecycleAdvancesRoundsAndCompletesTournament() {
        TournamentResponse tournament = tournamentService.createTournament(new CreateTournamentRequest(
                "Spring Knockout", "Valorant", TournamentFormat.KNOCKOUT,
                4, 10.0, 1000.0, TournamentStatus.REGISTRATION_OPEN));

        ParticipantResponse s1 = participantService.register(new RegisterSquadRequest(
                "Squad Alpha", "a@campus.edu", "CSE", "ALP", "Cap A",
                List.of("Cap A", "Player 2"), 5));
        ParticipantResponse s2 = participantService.register(new RegisterSquadRequest(
                "Squad Beta", "b@campus.edu", "ECE", "BET", "Cap B",
                List.of("Cap B", "Player 4"), 5));
        ParticipantResponse s3 = participantService.register(new RegisterSquadRequest(
                "Squad Gamma", "c@campus.edu", "IT", "GAM", "Cap C",
                List.of("Cap C", "Player 6"), 5));
        ParticipantResponse s4 = participantService.register(new RegisterSquadRequest(
                "Squad Delta", "d@campus.edu", "ME", "DEL", "Cap D",
                List.of("Cap D", "Player 8"), 5));

        tournamentService.enrollParticipant(tournament.id(), s1.id());
        tournamentService.enrollParticipant(tournament.id(), s2.id());
        tournamentService.enrollParticipant(tournament.id(), s3.id());
        tournamentService.enrollParticipant(tournament.id(), s4.id());

        // Duplicate enrollment & capacity check
        assertThrows(DuplicateRegistrationException.class,
                () -> tournamentService.enrollParticipant(tournament.id(), s1.id()));

        ParticipantResponse extra = participantService.register(new RegisterSoloPlayerRequest(
                "Extra Player", "e@campus.edu", "CSE", "ExtraGG", "CS999", "Gold"));
        assertThrows(TournamentFullException.class,
                () -> tournamentService.enrollParticipant(tournament.id(), extra.id()));

        // Generate Round 1 (2 semifinals)
        List<MatchResponse> roundOne = tournamentService.generateSchedule(tournament.id());
        assertEquals(2, roundOne.size());

        // Record Round 1 results -> automatically creates Round 2 Final
        matchService.recordResult(roundOne.get(0).id(), new RecordMatchResultRequest(2, 0, null, null));
        matchService.recordResult(roundOne.get(1).id(), new RecordMatchResultRequest(1, 2, null, null));

        List<MatchResponse> allMatches = matchService.listMatches(tournament.id(), null);
        assertEquals(3, allMatches.size());
        MatchResponse finalMatch = allMatches.stream()
                .filter(m -> m.roundNumber() == 2)
                .findFirst()
                .orElseThrow();
        assertEquals(MatchStatus.SCHEDULED, finalMatch.status());

        // Record Final result -> tournament becomes COMPLETED
        matchService.recordResult(finalMatch.id(), new RecordMatchResultRequest(3, 1, null, null));

        var detail = tournamentService.getTournamentDetail(tournament.id());
        assertEquals(TournamentStatus.COMPLETED, detail.tournament().status());

        List<LeaderboardEntryResponse> standings = detail.leaderboard();
        assertEquals(4, standings.size());
        assertEquals(finalMatch.participantAId(), standings.get(0).participantId());
        assertEquals(2, standings.get(0).points());

        // Exportable check
        TournamentExportResponse exported = tournamentService.exportTournament(tournament.id());
        assertTrue(exported.summary().contains("Spring Knockout"));
        assertEquals("COMPLETED", exported.data().get("status"));
    }
}
