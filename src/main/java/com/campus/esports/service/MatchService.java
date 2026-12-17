package com.campus.esports.service;

import com.campus.esports.dto.MatchResponse;
import com.campus.esports.dto.RecordMatchResultRequest;
import com.campus.esports.exception.InvalidMatchResultException;
import com.campus.esports.exception.ResourceNotFoundException;
import com.campus.esports.model.BattleRoyaleMatch;
import com.campus.esports.model.KnockoutMatch;
import com.campus.esports.model.LeagueMatch;
import com.campus.esports.model.Match;
import com.campus.esports.model.MatchStatus;
import com.campus.esports.model.Tournament;
import com.campus.esports.model.TournamentStatus;
import com.campus.esports.repository.JsonMatchRepository;
import com.campus.esports.repository.JsonTournamentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Application service managing match queries, polymorphic result recording,
 * knockout bracket round progression, and automatic tournament completion.
 */
@Service
public class MatchService {

    private final JsonMatchRepository matchRepository;
    private final JsonTournamentRepository tournamentRepository;
    private final ParticipantService participantService;

    /**
     * Constructs the match service.
     *
     * @param matchRepository      match repository
     * @param tournamentRepository tournament repository
     * @param participantService   participant service for name hydration
     */
    public MatchService(
            JsonMatchRepository matchRepository,
            JsonTournamentRepository tournamentRepository,
            ParticipantService participantService) {
        this.matchRepository = matchRepository;
        this.tournamentRepository = tournamentRepository;
        this.participantService = participantService;
    }

    /**
     * Lists matches optionally filtered by tournament ID and/or status.
     *
     * @param tournamentId optional parent tournament id
     * @param status       optional match status
     * @return hydrated match responses
     */
    public List<MatchResponse> listMatches(String tournamentId, MatchStatus status) {
        Map<String, String> tournamentTitles = tournamentRepository.findAll().stream()
                .collect(Collectors.toMap(Tournament::getId, Tournament::getTitle, (a, b) -> a));
        Map<String, String> participantNames = participantService.buildParticipantNameMap();

        return matchRepository.findAll().stream()
                .filter(m -> tournamentId == null || tournamentId.isBlank()
                        || tournamentId.trim().equals(m.getTournamentId()))
                .filter(m -> status == null || m.getStatus() == status)
                .sorted(Comparator.comparing(Match::getTournamentId)
                        .thenComparingInt(Match::getRoundNumber)
                        .thenComparing(Match::getScheduledTime))
                .map(m -> MatchResponse.from(
                        m,
                        tournamentTitles.getOrDefault(m.getTournamentId(), m.getTournamentId()),
                        participantNames))
                .toList();
    }

    /**
     * Retrieves a single hydrated match by ID.
     *
     * @param matchId match identifier
     * @return match DTO
     */
    public MatchResponse getMatch(String matchId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));
        String tournamentTitle = tournamentRepository.findById(match.getTournamentId())
                .map(Tournament::getTitle)
                .orElse(match.getTournamentId());
        return MatchResponse.from(match, tournamentTitle, participantService.buildParticipantNameMap());
    }

    /**
     * Records a result polymorphically onto a {@link KnockoutMatch}, {@link LeagueMatch},
     * or {@link BattleRoyaleMatch}, advancing knockout rounds or completing the tournament when appropriate.
     *
     * @param matchId match identifier
     * @param request result payload
     * @return updated match response
     */
    public MatchResponse recordResult(String matchId, RecordMatchResultRequest request) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));

        switch (match) {
            case KnockoutMatch ko -> {
                if (request.scoreA() == null || request.scoreB() == null) {
                    throw new InvalidMatchResultException("Both scoreA and scoreB are required for a Knockout match.");
                }
                ko.recordResult(request.scoreA(), request.scoreB());
            }
            case LeagueMatch lm -> {
                if (request.scoreA() == null || request.scoreB() == null) {
                    throw new InvalidMatchResultException("Both scoreA and scoreB are required for a League match.");
                }
                lm.recordResult(request.scoreA(), request.scoreB());
            }
            case BattleRoyaleMatch br -> {
                if (request.placements() == null || request.placements().isEmpty()) {
                    throw new InvalidMatchResultException("Placements map is required for a Battle Royale match.");
                }
                br.recordResult(request.placements(), request.kills());
            }
            default -> throw new IllegalStateException("Unsupported Match subtype: " + match.getClass());
        }

        matchRepository.save(match);

        Tournament tournament = tournamentRepository.findById(match.getTournamentId()).orElse(null);
        if (tournament != null) {
            advanceTournamentState(tournament, match);
        }

        String tournamentTitle = tournament != null ? tournament.getTitle() : match.getTournamentId();
        return MatchResponse.from(match, tournamentTitle, participantService.buildParticipantNameMap());
    }

    private void advanceTournamentState(Tournament tournament, Match updatedMatch) {
        List<Match> allMatches = matchRepository.findByTournamentId(tournament.getId());

        if (updatedMatch instanceof KnockoutMatch) {
            int currentRound = updatedMatch.getRoundNumber();
            boolean currentRoundFinished = allMatches.stream()
                    .filter(m -> m.getRoundNumber() == currentRound)
                    .allMatch(m -> m.getStatus() == MatchStatus.COMPLETED);

            if (!currentRoundFinished) {
                return;
            }

            boolean nextRoundAlreadyExists = allMatches.stream()
                    .anyMatch(m -> m.getRoundNumber() == currentRound + 1);
            if (nextRoundAlreadyExists) {
                boolean allDone = allMatches.stream().allMatch(m -> m.getStatus() == MatchStatus.COMPLETED);
                if (allDone) {
                    tournament.setStatus(TournamentStatus.COMPLETED);
                    tournamentRepository.save(tournament);
                }
                return;
            }

            List<String> activeParticipants = computeRemainingKnockoutCompetitors(tournament, allMatches);
            if (activeParticipants.size() == 1) {
                tournament.setStatus(TournamentStatus.COMPLETED);
                tournamentRepository.save(tournament);
                return;
            }

            if (activeParticipants.size() >= 2) {
                List<Match> nextRoundMatches = createNextKnockoutRound(
                        tournament.getId(),
                        currentRound + 1,
                        activeParticipants);
                matchRepository.saveAll(nextRoundMatches);
                for (Match next : nextRoundMatches) {
                    tournament.addMatchId(next.getId());
                }
                tournamentRepository.save(tournament);
            }
            return;
        }

        boolean allCompleted = !allMatches.isEmpty()
                && allMatches.stream().allMatch(m -> m.getStatus() == MatchStatus.COMPLETED);
        if (allCompleted) {
            tournament.setStatus(TournamentStatus.COMPLETED);
            tournamentRepository.save(tournament);
        }
    }

    private List<String> computeRemainingKnockoutCompetitors(Tournament tournament, List<Match> matches) {
        Set<String> eliminated = new HashSet<>();
        for (Match match : matches) {
            if (match instanceof KnockoutMatch ko && ko.getStatus() == MatchStatus.COMPLETED) {
                String winner = ko.getWinnerId();
                for (String pid : ko.getParticipantIds()) {
                    if (!pid.equals(winner)) {
                        eliminated.add(pid);
                    }
                }
            }
        }
        List<String> remaining = new ArrayList<>();
        for (String pid : tournament.getParticipantIds()) {
            if (!eliminated.contains(pid)) {
                remaining.add(pid);
            }
        }
        return remaining;
    }

    private List<Match> createNextKnockoutRound(String tournamentId, int nextRound, List<String> activeParticipants) {
        int n = activeParticipants.size();
        int prevPow2 = Integer.highestOneBit(n);
        int matchCount = (n == prevPow2) ? (n / 2) : (n - prevPow2);
        int byeCount = n - (2 * matchCount);
        int bestOf = (n == 2) ? 5 : 3;

        List<Match> created = new ArrayList<>();
        Instant baseTime = Instant.now().plus(2, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MINUTES);

        for (int i = 0; i < matchCount; i++) {
            String idA = activeParticipants.get(byeCount + (2 * i));
            String idB = activeParticipants.get(byeCount + (2 * i) + 1);
            created.add(new KnockoutMatch(
                    "M-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                    tournamentId,
                    nextRound,
                    MatchStatus.SCHEDULED,
                    baseTime.plus(i * 45L, ChronoUnit.MINUTES),
                    null,
                    idA,
                    idB,
                    0,
                    0,
                    bestOf));
        }
        return created;
    }
}
