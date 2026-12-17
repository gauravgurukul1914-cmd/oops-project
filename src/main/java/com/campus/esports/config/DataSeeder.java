package com.campus.esports.config;

import com.campus.esports.model.BattleRoyaleMatch;
import com.campus.esports.model.KnockoutMatch;
import com.campus.esports.model.LeagueMatch;
import com.campus.esports.model.Match;
import com.campus.esports.model.MatchStatus;
import com.campus.esports.model.Participant;
import com.campus.esports.model.SoloPlayer;
import com.campus.esports.model.Squad;
import com.campus.esports.model.Tournament;
import com.campus.esports.model.TournamentFormat;
import com.campus.esports.model.TournamentStatus;
import com.campus.esports.repository.JsonDataStore;
import com.campus.esports.repository.JsonMatchRepository;
import com.campus.esports.repository.JsonParticipantRepository;
import com.campus.esports.repository.JsonTournamentRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Populates realistic campus esports tournaments, solo players, squads, and matches
 * on initial startup whenever the JSON persistence store is empty.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private final JsonDataStore dataStore;
    private final JsonTournamentRepository tournamentRepository;
    private final JsonParticipantRepository participantRepository;
    private final JsonMatchRepository matchRepository;

    /**
     * Constructs the seeder with repositories backed by {@link JsonDataStore}.
     *
     * @param dataStore             shared data store
     * @param tournamentRepository  tournament repository
     * @param participantRepository participant repository
     * @param matchRepository       match repository
     */
    public DataSeeder(
            JsonDataStore dataStore,
            JsonTournamentRepository tournamentRepository,
            JsonParticipantRepository participantRepository,
            JsonMatchRepository matchRepository) {
        this.dataStore = dataStore;
        this.tournamentRepository = tournamentRepository;
        this.participantRepository = participantRepository;
        this.matchRepository = matchRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!dataStore.isEmpty()) {
            return;
        }

        Instant now = Instant.now().truncatedTo(ChronoUnit.MINUTES);

        // Seed Squads
        List<Participant> seededParticipants = List.of(
                new Squad(
                        "SQ-VLR-01",
                        "Nova Vanguard",
                        "nova.vanguard@campus.edu",
                        "Computer Science",
                        now.minus(5, ChronoUnit.DAYS),
                        "NVG",
                        "Aarav Sharma",
                        List.of("Aarav Sharma", "Rishi Menon", "Karan Kapoor", "Siddharth Nair", "Nikhil Roy"),
                        5),
                new Squad(
                        "SQ-VLR-02",
                        "CyberTitans",
                        "cybertitans@campus.edu",
                        "Information Tech",
                        now.minus(4, ChronoUnit.DAYS),
                        "CYB",
                        "Priya Nair",
                        List.of("Priya Nair", "Ishaan Kulkarni", "Tanvi Deshmukh", "Varun Hegde", "Aditya Sen"),
                        5),
                new Squad(
                        "SQ-VLR-03",
                        "Apex Phantoms",
                        "apex.phantoms@campus.edu",
                        "Electronics",
                        now.minus(4, ChronoUnit.DAYS),
                        "APX",
                        "Rohan Verma",
                        List.of("Rohan Verma", "Kabir Bhatia", "Neha Sinha", "Yash Tiwari", "Gaurav Jain"),
                        5),
                new Squad(
                        "SQ-VLR-04",
                        "Quantum Surge",
                        "quantum.surge@campus.edu",
                        "AI & Data Science",
                        now.minus(3, ChronoUnit.DAYS),
                        "QSG",
                        "Sneha Iyer",
                        List.of("Sneha Iyer", "Pranav Rao", "Harshita Bose", "Manav Gupta", "Samarth Pillai"),
                        5),
                new Squad(
                        "SQ-BR-05",
                        "Shadow Wolves",
                        "shadow.wolves@campus.edu",
                        "Mechanical",
                        now.minus(3, ChronoUnit.DAYS),
                        "SHW",
                        "Kabir Malhotra",
                        List.of("Kabir Malhotra", "Omkar Joshi", "Rehan Ali", "Vikas Reddy"),
                        4),
                new Squad(
                        "SQ-BR-06",
                        "Crimson Horizon",
                        "crimson.horizon@campus.edu",
                        "Electrical",
                        now.minus(2, ChronoUnit.DAYS),
                        "CRH",
                        "Ananya Das",
                        List.of("Ananya Das", "Shreya Roy", "Kunal Saxena", "Dhruv Bhatt"),
                        4),

                // Seed Solo Players
                new SoloPlayer(
                        "PL-FIFA-01",
                        "Vikram Menon",
                        "vikram.menon@campus.edu",
                        "Computer Science",
                        now.minus(5, ChronoUnit.DAYS),
                        "VikStrike",
                        "CS23B1042",
                        "Diamond II"),
                new SoloPlayer(
                        "PL-FIFA-02",
                        "Zoya Khan",
                        "zoya.khan@campus.edu",
                        "Electronics",
                        now.minus(4, ChronoUnit.DAYS),
                        "ZoyaKicks",
                        "EC22B1018",
                        "Platinum I"),
                new SoloPlayer(
                        "PL-FIFA-03",
                        "Devansh Patel",
                        "devansh.patel@campus.edu",
                        "Information Tech",
                        now.minus(4, ChronoUnit.DAYS),
                        "DevGoal",
                        "IT24B1091",
                        "Diamond I"),
                new SoloPlayer(
                        "PL-FIFA-04",
                        "Meera Krishnan",
                        "meera.krishnan@campus.edu",
                        "AI & Data Science",
                        now.minus(3, ChronoUnit.DAYS),
                        "MeeraFC",
                        "DS23B1055",
                        "Immortal"),
                new SoloPlayer(
                        "PL-SOLO-05",
                        "Arjun Rao",
                        "arjun.rao@campus.edu",
                        "Mechanical",
                        now.minus(2, ChronoUnit.DAYS),
                        "ArjunGG",
                        "ME24B1007",
                        "Gold III"),
                new SoloPlayer(
                        "PL-SOLO-06",
                        "Tanya Joshi",
                        "tanya.joshi@campus.edu",
                        "Computer Science",
                        now.minus(1, ChronoUnit.DAYS),
                        "TanyaAce",
                        "CS24B1112",
                        "Ascendant I")
        );

        for (Participant participant : seededParticipants) {
            participantRepository.save(participant);
        }

        // Seed Matches
        KnockoutMatch valSemis1 = new KnockoutMatch(
                "M-VAL-R1A",
                "TRN-VAL-01",
                1,
                MatchStatus.COMPLETED,
                now.minus(18, ChronoUnit.HOURS),
                "SQ-VLR-01",
                "SQ-VLR-01",
                "SQ-VLR-02",
                2,
                1,
                3);
        KnockoutMatch valSemis2 = new KnockoutMatch(
                "M-VAL-R1B",
                "TRN-VAL-01",
                1,
                MatchStatus.COMPLETED,
                now.minus(16, ChronoUnit.HOURS),
                "SQ-VLR-03",
                "SQ-VLR-03",
                "SQ-VLR-04",
                2,
                0,
                3);
        KnockoutMatch valFinal = new KnockoutMatch(
                "M-VAL-FIN",
                "TRN-VAL-01",
                2,
                MatchStatus.SCHEDULED,
                now.plus(3, ChronoUnit.HOURS),
                null,
                "SQ-VLR-01",
                "SQ-VLR-03",
                0,
                0,
                5);

        LeagueMatch fifaM1 = new LeagueMatch(
                "M-FIFA-01", "TRN-FIFA-01", 1, MatchStatus.COMPLETED,
                now.minus(24, ChronoUnit.HOURS), "PL-FIFA-01", "PL-FIFA-01", "PL-FIFA-04", 3, 1, true);
        LeagueMatch fifaM2 = new LeagueMatch(
                "M-FIFA-02", "TRN-FIFA-01", 1, MatchStatus.COMPLETED,
                now.minus(22, ChronoUnit.HOURS), null, "PL-FIFA-02", "PL-FIFA-03", 2, 2, true);
        LeagueMatch fifaM3 = new LeagueMatch(
                "M-FIFA-03", "TRN-FIFA-01", 2, MatchStatus.COMPLETED,
                now.minus(12, ChronoUnit.HOURS), "PL-FIFA-01", "PL-FIFA-01", "PL-FIFA-03", 1, 0, true);
        LeagueMatch fifaM4 = new LeagueMatch(
                "M-FIFA-04", "TRN-FIFA-01", 2, MatchStatus.COMPLETED,
                now.minus(10, ChronoUnit.HOURS), "PL-FIFA-04", "PL-FIFA-04", "PL-FIFA-02", 2, 1, true);
        LeagueMatch fifaM5 = new LeagueMatch(
                "M-FIFA-05", "TRN-FIFA-01", 3, MatchStatus.SCHEDULED,
                now.plus(2, ChronoUnit.HOURS), null, "PL-FIFA-01", "PL-FIFA-02", 0, 0, true);
        LeagueMatch fifaM6 = new LeagueMatch(
                "M-FIFA-06", "TRN-FIFA-01", 3, MatchStatus.SCHEDULED,
                now.plus(4, ChronoUnit.HOURS), null, "PL-FIFA-03", "PL-FIFA-04", 0, 0, true);

        Map<String, Integer> brGame1Placements = new LinkedHashMap<>();
        brGame1Placements.put("SQ-VLR-03", 1);
        brGame1Placements.put("SQ-BR-05", 2);
        brGame1Placements.put("SQ-VLR-01", 3);
        brGame1Placements.put("SQ-BR-06", 4);
        brGame1Placements.put("SQ-VLR-04", 5);

        Map<String, Integer> brGame1Kills = new LinkedHashMap<>();
        brGame1Kills.put("SQ-VLR-03", 11);
        brGame1Kills.put("SQ-BR-05", 8);
        brGame1Kills.put("SQ-VLR-01", 9);
        brGame1Kills.put("SQ-BR-06", 5);
        brGame1Kills.put("SQ-VLR-04", 4);

        Map<String, Integer> brGame2InitPlacements = new LinkedHashMap<>();
        Map<String, Integer> brGame2InitKills = new LinkedHashMap<>();
        for (String pid : List.of("SQ-VLR-01", "SQ-VLR-03", "SQ-VLR-04", "SQ-BR-05", "SQ-BR-06")) {
            brGame2InitPlacements.put(pid, 0);
            brGame2InitKills.put(pid, 0);
        }

        BattleRoyaleMatch brG1 = new BattleRoyaleMatch(
                "M-BR-G1",
                "TRN-APEX-01",
                1,
                MatchStatus.COMPLETED,
                now.minus(6, ChronoUnit.HOURS),
                "SQ-VLR-03",
                "BR-APEX01-G1",
                brGame1Placements,
                brGame1Kills);
        BattleRoyaleMatch brG2 = new BattleRoyaleMatch(
                "M-BR-G2",
                "TRN-APEX-01",
                2,
                MatchStatus.SCHEDULED,
                now.plus(5, ChronoUnit.HOURS),
                null,
                "BR-APEX01-G2",
                brGame2InitPlacements,
                brGame2InitKills);

        List<Match> seededMatches = List.of(
                valSemis1, valSemis2, valFinal,
                fifaM1, fifaM2, fifaM3, fifaM4, fifaM5, fifaM6,
                brG1, brG2);
        matchRepository.saveAll(seededMatches);

        // Seed Tournaments
        Tournament valMasters = new Tournament(
                "TRN-VAL-01",
                "Campus Valorant Masters",
                "Valorant",
                TournamentFormat.KNOCKOUT,
                8,
                TournamentStatus.IN_PROGRESS,
                15.0,
                1500.0,
                List.of("SQ-VLR-01", "SQ-VLR-02", "SQ-VLR-03", "SQ-VLR-04"),
                List.of("M-VAL-R1A", "M-VAL-R1B", "M-VAL-FIN"));

        Tournament fifaLeague = new Tournament(
                "TRN-FIFA-01",
                "Inter-Dept EA FC League",
                "EA FC 25",
                TournamentFormat.LEAGUE,
                6,
                TournamentStatus.IN_PROGRESS,
                5.0,
                800.0,
                List.of("PL-FIFA-01", "PL-FIFA-02", "PL-FIFA-03", "PL-FIFA-04"),
                List.of("M-FIFA-01", "M-FIFA-02", "M-FIFA-03", "M-FIFA-04", "M-FIFA-05", "M-FIFA-06"));

        Tournament apexCup = new Tournament(
                "TRN-APEX-01",
                "Apex Campus Royale Cup",
                "Apex Legends",
                TournamentFormat.BATTLE_ROYALE,
                16,
                TournamentStatus.IN_PROGRESS,
                10.0,
                1200.0,
                List.of("SQ-VLR-01", "SQ-VLR-03", "SQ-VLR-04", "SQ-BR-05", "SQ-BR-06"),
                List.of("M-BR-G1", "M-BR-G2"));

        Tournament cs2Open = new Tournament(
                "TRN-CS2-01",
                "Freshers CS2 Open Cup",
                "Counter-Strike 2",
                TournamentFormat.KNOCKOUT,
                8,
                TournamentStatus.REGISTRATION_OPEN,
                0.0,
                600.0,
                List.of("SQ-BR-05", "SQ-BR-06"),
                List.of());

        tournamentRepository.save(valMasters);
        tournamentRepository.save(fifaLeague);
        tournamentRepository.save(apexCup);
        tournamentRepository.save(cs2Open);
    }
}
