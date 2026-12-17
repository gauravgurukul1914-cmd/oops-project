package com.campus.esports.model;

import com.campus.esports.config.StorageProperties;
import com.campus.esports.exception.DuplicateRegistrationException;
import com.campus.esports.exception.InvalidMatchResultException;
import com.campus.esports.exception.TournamentFullException;
import com.campus.esports.repository.JsonDataStore;
import com.campus.esports.repository.JsonMatchRepository;
import com.campus.esports.repository.JsonParticipantRepository;
import com.campus.esports.repository.JsonTournamentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainValidationTest {

    @Test
    void squadAndTournamentEnforceDefensiveCopying() {
        List<String> mutableMembers = new ArrayList<>(List.of("Alice", "Bob"));
        Squad squad = new Squad(
                "SQ-1", "Alpha", "alpha@campus.edu", "CSE", Instant.now(),
                "ALP", "Alice", mutableMembers, 4);

        mutableMembers.add("Charlie");
        assertEquals(2, squad.getRosterSize());
        assertThrows(UnsupportedOperationException.class, () -> squad.getMemberNames().add("Eve"));

        Tournament tournament = new Tournament(
                "TRN-1", "Winter Cup", "Valorant", TournamentFormat.KNOCKOUT,
                2, TournamentStatus.REGISTRATION_OPEN, 0.0, 500.0, List.of(), List.of());
        tournament.enrollParticipant("SQ-1");

        assertThrows(UnsupportedOperationException.class, () -> tournament.getParticipantIds().add("SQ-2"));
    }

    @Test
    void tournamentThrowsDuplicateAndFullExceptions() {
        Tournament tournament = new Tournament(
                "TRN-2", "Duo Cup", "Rocket League", TournamentFormat.KNOCKOUT,
                2, TournamentStatus.REGISTRATION_OPEN, 5.0, 200.0, List.of(), List.of());

        tournament.enrollParticipant("P1");
        assertThrows(DuplicateRegistrationException.class, () -> tournament.enrollParticipant("P1"));

        tournament.enrollParticipant("P2");
        assertThrows(TournamentFullException.class, () -> tournament.enrollParticipant("P3"));
    }

    @Test
    void matchesRejectInvalidScoresAndDuplicatePlacements() {
        KnockoutMatch ko = new KnockoutMatch(
                "M1", "T1", 1, MatchStatus.SCHEDULED, Instant.now(),
                null, "P1", "P2", 0, 0, 3);

        assertThrows(InvalidMatchResultException.class, () -> ko.recordResult(-1, 2));
        assertThrows(InvalidMatchResultException.class, () -> ko.recordResult(1, 1));

        LeagueMatch league = new LeagueMatch(
                "M2", "T2", 1, MatchStatus.SCHEDULED, Instant.now(),
                null, "P1", "P2", 0, 0, false);
        assertThrows(InvalidMatchResultException.class, () -> league.recordResult(2, 2));

        BattleRoyaleMatch br = new BattleRoyaleMatch(
                "M3", "T3", 1, MatchStatus.SCHEDULED, Instant.now(),
                null, "LOBBY-1", Map.of("P1", 0, "P2", 0), Map.of("P1", 0, "P2", 0));

        assertThrows(InvalidMatchResultException.class,
                () -> br.recordResult(Map.of("P1", 1, "P2", 1), Map.of("P1", 3, "P2", 1)));
        assertThrows(InvalidMatchResultException.class,
                () -> br.recordResult(Map.of("P1", 1, "P2", 2), Map.of("P1", -2, "P2", 1)));
    }

    @Test
    void constructorValidationRejectsInvalidParticipantAndTournamentFields() {
        assertThrows(IllegalArgumentException.class, () -> new SoloPlayer(
                "P1", "Sam", "invalid-email", "CSE", Instant.now(), "Sammy", "CS01", "Gold"));
        assertThrows(IllegalArgumentException.class, () -> new KnockoutMatch(
                "M1", "T1", 1, MatchStatus.SCHEDULED, Instant.now(), null, "P1", "P2", 0, 0, 2));
        assertThrows(IllegalArgumentException.class, () -> new Tournament(
                "T1", "Cup", "CS2", TournamentFormat.KNOCKOUT, 1, TournamentStatus.UPCOMING,
                0, 100, List.of(), List.of()));
    }

    @Test
    void jsonDataStorePersistsAndReloadsPolymorphicTypes(@TempDir Path tempDir) {
        Path storeFile = tempDir.resolve("store.json");
        StorageProperties props = new StorageProperties();
        props.setFile(storeFile.toString());

        JsonDataStore store = new JsonDataStore(props);
        JsonParticipantRepository participantRepo = new JsonParticipantRepository(store);
        JsonMatchRepository matchRepo = new JsonMatchRepository(store);
        JsonTournamentRepository tournamentRepo = new JsonTournamentRepository(store);

        SoloPlayer solo = new SoloPlayer(
                "PL-1", "Aarav", "aarav@campus.edu", "CSE", Instant.now(),
                "AaravOP", "CS24B01", "Diamond");
        Squad squad = new Squad(
                "SQ-1", "Titans", "titans@campus.edu", "ECE", Instant.now(),
                "TTN", "Rohan", List.of("Rohan", "Kabir"), 5);
        participantRepo.save(solo);
        participantRepo.save(squad);

        Map<String, Integer> placements = new LinkedHashMap<>();
        placements.put("PL-1", 1);
        placements.put("SQ-1", 2);
        BattleRoyaleMatch br = new BattleRoyaleMatch(
                "M-BR", "TRN-1", 1, MatchStatus.COMPLETED, Instant.now(),
                "PL-1", "BR-TEST", placements, Map.of("PL-1", 6, "SQ-1", 3));
        matchRepo.save(br);

        Tournament t = new Tournament(
                "TRN-1", "Test Royale", "Apex", TournamentFormat.BATTLE_ROYALE,
                8, TournamentStatus.IN_PROGRESS, 0, 500, List.of("PL-1", "SQ-1"), List.of("M-BR"));
        tournamentRepo.save(t);

        // Reload cleanly into a brand new JsonDataStore instance from disk
        JsonDataStore reloadedStore = new JsonDataStore(props);
        JsonParticipantRepository reloadedParticipants = new JsonParticipantRepository(reloadedStore);
        JsonMatchRepository reloadedMatches = new JsonMatchRepository(reloadedStore);
        JsonTournamentRepository reloadedTournaments = new JsonTournamentRepository(reloadedStore);

        assertTrue(reloadedParticipants.findById("PL-1").orElseThrow() instanceof SoloPlayer);
        assertTrue(reloadedParticipants.findById("SQ-1").orElseThrow() instanceof Squad);
        assertTrue(reloadedMatches.findById("M-BR").orElseThrow() instanceof BattleRoyaleMatch);
        assertEquals(18, reloadedMatches.findById("M-BR").orElseThrow().calculatePoints("PL-1"));
        assertEquals("Test Royale", reloadedTournaments.findById("TRN-1").orElseThrow().getTitle());
    }
}
