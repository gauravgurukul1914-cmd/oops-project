package com.campus.esports.service;

import com.campus.esports.dto.CreateTournamentRequest;
import com.campus.esports.dto.LeaderboardEntryResponse;
import com.campus.esports.dto.MatchResponse;
import com.campus.esports.dto.ParticipantResponse;
import com.campus.esports.dto.TournamentDetailResponse;
import com.campus.esports.dto.TournamentExportResponse;
import com.campus.esports.dto.TournamentResponse;
import com.campus.esports.exception.ResourceNotFoundException;
import com.campus.esports.factory.StrategyFactory;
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
import com.campus.esports.repository.JsonMatchRepository;
import com.campus.esports.repository.JsonParticipantRepository;
import com.campus.esports.repository.JsonTournamentRepository;
import com.campus.esports.strategy.BracketGenerator;
import com.campus.esports.strategy.ScoringStrategy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Application service orchestrating tournament lifecycle, participant enrollment,
 * polymorphic bracket generation, and dynamic strategy-backed standings computation.
 */
@Service
public class TournamentService {

    private final JsonTournamentRepository tournamentRepository;
    private final JsonParticipantRepository participantRepository;
    private final JsonMatchRepository matchRepository;
    private final StrategyFactory strategyFactory;
    private final ParticipantService participantService;

    /**
     * Constructs the tournament service.
     *
     * @param tournamentRepository  tournament repository
     * @param participantRepository participant repository
     * @param matchRepository       match repository
     * @param strategyFactory       strategy/generator factory
     * @param participantService    participant service
     */
    public TournamentService(
            JsonTournamentRepository tournamentRepository,
            JsonParticipantRepository participantRepository,
            JsonMatchRepository matchRepository,
            StrategyFactory strategyFactory,
            ParticipantService participantService) {
        this.tournamentRepository = tournamentRepository;
        this.participantRepository = participantRepository;
        this.matchRepository = matchRepository;
        this.strategyFactory = strategyFactory;
        this.participantService = participantService;
    }

    /**
     * Creates and persists a new tournament.
     *
     * @param request tournament creation payload
     * @return created tournament response
     */
    public TournamentResponse createTournament(CreateTournamentRequest request) {
        TournamentStatus initialStatus = request.status() != null
                ? request.status()
                : TournamentStatus.REGISTRATION_OPEN;

        Tournament tournament = new Tournament(
                "TRN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                request.title(),
                request.gameTitle(),
                request.formatType(),
                request.maxParticipants(),
                initialStatus,
                request.registrationFee(),
                request.prizePool(),
                List.of(),
                List.of());

        Tournament saved = tournamentRepository.save(tournament);
        return TournamentResponse.from(saved);
    }

    /**
     * Lists tournaments optionally filtered by status and/or format.
     *
     * @param status optional status filter
     * @param format optional format filter
     * @return matching tournament summaries
     */
    public List<TournamentResponse> listTournaments(TournamentStatus status, TournamentFormat format) {
        return tournamentRepository.findAll().stream()
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> format == null || t.getFormatType() == format)
                .sorted(Comparator.comparing(Tournament::getTitle, String.CASE_INSENSITIVE_ORDER))
                .map(TournamentResponse::from)
                .toList();
    }

    /**
     * Loads full tournament details including roster, matches, and computed standings.
     *
     * @param id tournament identifier
     * @return detailed tournament projection
     */
    public TournamentDetailResponse getTournamentDetail(String id) {
        Tournament tournament = findTournamentOrThrow(id);
        List<Participant> enrolled = resolveEnrolledParticipants(tournament);
        List<Match> matches = findSortedTournamentMatches(tournament.getId());
        Map<String, String> nameMap = participantService.buildParticipantNameMap();

        List<ParticipantResponse> participantDtos = enrolled.stream()
                .map(ParticipantResponse::from)
                .toList();
        List<MatchResponse> matchDtos = matches.stream()
                .map(m -> MatchResponse.from(m, tournament.getTitle(), nameMap))
                .toList();
        List<LeaderboardEntryResponse> leaderboard = buildLeaderboardEntries(tournament, enrolled, matches);

        return new TournamentDetailResponse(
                TournamentResponse.from(tournament),
                participantDtos,
                matchDtos,
                leaderboard);
    }

    /**
     * Enrolls an existing eligible participant into a tournament while enforcing capacity and duplicate rules.
     *
     * @param tournamentId  target tournament id
     * @param participantId participant id to enroll
     * @return updated tournament summary
     */
    public TournamentResponse enrollParticipant(String tournamentId, String participantId) {
        Tournament tournament = findTournamentOrThrow(tournamentId);
        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + participantId));

        participant.validateEligibility();
        tournament.enrollParticipant(participant.getId());
        Tournament saved = tournamentRepository.save(tournament);
        return TournamentResponse.from(saved);
    }

    /**
     * Generates a polymorphic match schedule/bracket using {@link StrategyFactory}.
     *
     * @param tournamentId tournament identifier
     * @return list of generated matches
     */
    public List<MatchResponse> generateSchedule(String tournamentId) {
        Tournament tournament = findTournamentOrThrow(tournamentId);
        List<Match> existingMatches = matchRepository.findByTournamentId(tournament.getId());
        boolean anyCompleted = existingMatches.stream()
                .anyMatch(m -> m.getStatus() == MatchStatus.COMPLETED);
        if (anyCompleted) {
            throw new IllegalStateException(
                    "Cannot regenerate bracket or schedule after matches have already been completed.");
        }
        if (!existingMatches.isEmpty()) {
            matchRepository.deleteByTournamentId(tournament.getId());
        }

        List<Participant> enrolled = resolveEnrolledParticipants(tournament);
        BracketGenerator generator = strategyFactory.getBracketGenerator(tournament.getFormatType());
        List<Match> generatedMatches = generator.generateSchedule(tournament, enrolled);

        matchRepository.saveAll(generatedMatches);
        List<String> generatedIds = generatedMatches.stream().map(Match::getId).toList();
        tournament.replaceMatchIds(generatedIds);
        tournament.setStatus(TournamentStatus.IN_PROGRESS);
        tournamentRepository.save(tournament);

        Map<String, String> nameMap = participantService.buildParticipantNameMap();
        return generatedMatches.stream()
                .map(m -> MatchResponse.from(m, tournament.getTitle(), nameMap))
                .toList();
    }

    /**
     * Computes live ordered tournament standings using the format's {@link com.campus.esports.strategy.ScoringStrategy}.
     *
     * @param tournamentId tournament identifier
     * @return ranked leaderboard entries
     */
    public List<LeaderboardEntryResponse> getStandings(String tournamentId) {
        Tournament tournament = findTournamentOrThrow(tournamentId);
        List<Participant> enrolled = resolveEnrolledParticipants(tournament);
        List<Match> matches = findSortedTournamentMatches(tournament.getId());
        return buildLeaderboardEntries(tournament, enrolled, matches);
    }

    /**
     * Exports formatted summary and structured tournament data via {@link com.campus.esports.model.Exportable}.
     *
     * @param tournamentId tournament identifier
     * @return export payload
     */
    public TournamentExportResponse exportTournament(String tournamentId) {
        Tournament tournament = findTournamentOrThrow(tournamentId);
        List<LeaderboardEntryResponse> leaderboard = getStandings(tournamentId);
        return new TournamentExportResponse(
                tournament.exportSummary(),
                tournament.exportStructuredData(),
                leaderboard);
    }

    /**
     * Updates a tournament's lifecycle status (e.g., {@code ARCHIVED}).
     *
     * @param tournamentId tournament identifier
     * @param status       target status
     * @return updated tournament summary
     */
    public TournamentResponse updateStatus(String tournamentId, TournamentStatus status) {
        Tournament tournament = findTournamentOrThrow(tournamentId);
        tournament.setStatus(status);
        return TournamentResponse.from(tournamentRepository.save(tournament));
    }

    /**
     * Deletes a tournament and all of its associated matches.
     *
     * @param tournamentId tournament identifier
     */
    public void deleteTournament(String tournamentId) {
        findTournamentOrThrow(tournamentId);
        matchRepository.deleteByTournamentId(tournamentId);
        tournamentRepository.deleteById(tournamentId);
    }

    private Tournament findTournamentOrThrow(String tournamentId) {
        return tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tournament not found: " + tournamentId));
    }

    private List<Participant> resolveEnrolledParticipants(Tournament tournament) {
        List<Participant> enrolled = new ArrayList<>();
        for (String pid : tournament.getParticipantIds()) {
            participantRepository.findById(pid).ifPresent(enrolled::add);
        }
        return enrolled;
    }

    private List<Match> findSortedTournamentMatches(String tournamentId) {
        return matchRepository.findByTournamentId(tournamentId).stream()
                .sorted(Comparator.comparingInt(Match::getRoundNumber)
                        .thenComparing(Match::getScheduledTime))
                .toList();
    }

    private List<LeaderboardEntryResponse> buildLeaderboardEntries(
            Tournament tournament,
            List<Participant> enrolled,
            List<Match> matches) {

        ScoringStrategy strategy = strategyFactory.getScoringStrategy(tournament.getFormatType());
        Map<String, Integer> standings = strategy.computeStandings(matches, enrolled);

        Map<String, Participant> byId = new LinkedHashMap<>();
        for (Participant p : enrolled) {
            byId.put(p.getId(), p);
        }

        List<LeaderboardEntryResponse> rows = new ArrayList<>();
        int rank = 1;
        for (Map.Entry<String, Integer> entry : standings.entrySet()) {
            String pid = entry.getKey();
            Participant p = byId.get(pid);
            if (p == null) {
                continue;
            }
            ParticipantStats stats = computeStats(pid, matches);
            String tagOrHandle = switch (p) {
                case SoloPlayer solo -> "@" + solo.getGamerTag();
                case Squad squad -> "[" + squad.getTeamTag() + "]";
                default -> p.getParticipantType();
            };

            rows.add(new LeaderboardEntryResponse(
                    rank++,
                    pid,
                    p.getName(),
                    p.getParticipantType(),
                    tagOrHandle,
                    entry.getValue(),
                    stats.played,
                    stats.wins,
                    stats.draws,
                    stats.losses,
                    stats.scoreDiff,
                    stats.totalKills));
        }
        return rows;
    }

    private ParticipantStats computeStats(String participantId, List<Match> matches) {
        int played = 0;
        int wins = 0;
        int draws = 0;
        int losses = 0;
        int scoreDiff = 0;
        int totalKills = 0;

        for (Match match : matches) {
            if (match.getStatus() != MatchStatus.COMPLETED || !match.involvesParticipant(participantId)) {
                continue;
            }
            played++;
            switch (match) {
                case KnockoutMatch ko -> {
                    boolean isA = Objects.equals(ko.getParticipantAId(), participantId);
                    int selfScore = isA ? ko.getScoreA() : ko.getScoreB();
                    int oppScore = isA ? ko.getScoreB() : ko.getScoreA();
                    scoreDiff += (selfScore - oppScore);
                    if (Objects.equals(ko.getWinnerId(), participantId)) {
                        wins++;
                    } else {
                        losses++;
                    }
                }
                case LeagueMatch lm -> {
                    boolean isA = Objects.equals(lm.getParticipantAId(), participantId);
                    int selfScore = isA ? lm.getScoreA() : lm.getScoreB();
                    int oppScore = isA ? lm.getScoreB() : lm.getScoreA();
                    scoreDiff += (selfScore - oppScore);
                    if (selfScore == oppScore) {
                        draws++;
                    } else if (selfScore > oppScore) {
                        wins++;
                    } else {
                        losses++;
                    }
                }
                case BattleRoyaleMatch br -> {
                    int placement = br.getPlacements().getOrDefault(participantId, 0);
                    if (placement == 1) {
                        wins++;
                    } else if (placement > 1) {
                        losses++;
                    }
                    totalKills += br.getKills().getOrDefault(participantId, 0);
                }
                default -> {
                    // No-op for future match extensions
                }
            }
        }
        return new ParticipantStats(played, wins, draws, losses, scoreDiff, totalKills);
    }

    private record ParticipantStats(int played, int wins, int draws, int losses, int scoreDiff, int totalKills) {
    }
}
