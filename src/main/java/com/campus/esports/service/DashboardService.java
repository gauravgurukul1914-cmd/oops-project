package com.campus.esports.service;

import com.campus.esports.dto.ArchitectureMetricsResponse;
import com.campus.esports.dto.DashboardSummaryResponse;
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
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregation service supplying live KPI metrics for the dashboard and
 * polymorphic runtime counts for the OOP Architecture Explorer tab.
 */
@Service
public class DashboardService {

    private final JsonTournamentRepository tournamentRepository;
    private final JsonParticipantRepository participantRepository;
    private final JsonMatchRepository matchRepository;

    /**
     * Constructs the dashboard service.
     *
     * @param tournamentRepository  tournament repository
     * @param participantRepository participant repository
     * @param matchRepository       match repository
     */
    public DashboardService(
            JsonTournamentRepository tournamentRepository,
            JsonParticipantRepository participantRepository,
            JsonMatchRepository matchRepository) {
        this.tournamentRepository = tournamentRepository;
        this.participantRepository = participantRepository;
        this.matchRepository = matchRepository;
    }

    /**
     * Computes live KPI statistics across tournaments, participants, matches, and prize pools.
     *
     * @return dashboard summary DTO
     */
    public DashboardSummaryResponse getSummary() {
        List<Tournament> tournaments = tournamentRepository.findAll();
        List<Participant> participants = participantRepository.findAll();
        List<Match> matches = matchRepository.findAll();

        long activeTournaments = tournaments.stream()
                .filter(t -> t.getStatus() != TournamentStatus.ARCHIVED
                        && t.getStatus() != TournamentStatus.COMPLETED)
                .count();
        long soloPlayers = participants.stream().filter(SoloPlayer.class::isInstance).count();
        long squads = participants.stream().filter(Squad.class::isInstance).count();
        long completedMatches = matches.stream()
                .filter(m -> m.getStatus() == MatchStatus.COMPLETED)
                .count();
        double totalPrizePool = tournaments.stream()
                .filter(t -> t.getStatus() != TournamentStatus.ARCHIVED)
                .mapToDouble(Tournament::getPrizePool)
                .sum();

        return new DashboardSummaryResponse(
                activeTournaments,
                tournaments.size(),
                participants.size(),
                soloPlayers,
                squads,
                completedMatches,
                matches.size(),
                totalPrizePool);
    }

    /**
     * Computes runtime polymorphic subtype counts for the OOP Architecture Explorer view.
     *
     * @return live OOP architecture metrics DTO
     */
    public ArchitectureMetricsResponse getArchitectureMetrics() {
        List<Tournament> tournaments = tournamentRepository.findAll();
        List<Participant> participants = participantRepository.findAll();
        List<Match> matches = matchRepository.findAll();

        long soloCount = participants.stream().filter(SoloPlayer.class::isInstance).count();
        long squadCount = participants.stream().filter(Squad.class::isInstance).count();
        long koCount = matches.stream().filter(KnockoutMatch.class::isInstance).count();
        long leagueCount = matches.stream().filter(LeagueMatch.class::isInstance).count();
        long brCount = matches.stream().filter(BattleRoyaleMatch.class::isInstance).count();

        Map<TournamentFormat, Long> formatCounts = new EnumMap<>(TournamentFormat.class);
        for (TournamentFormat format : TournamentFormat.values()) {
            formatCounts.put(format, 0L);
        }
        for (Tournament tournament : tournaments) {
            formatCounts.merge(tournament.getFormatType(), 1L, Long::sum);
        }

        Map<String, Long> formatMap = new LinkedHashMap<>();
        for (Map.Entry<TournamentFormat, Long> entry : formatCounts.entrySet()) {
            formatMap.put(entry.getKey().name(), entry.getValue());
        }

        return new ArchitectureMetricsResponse(
                soloCount,
                squadCount,
                koCount,
                leagueCount,
                brCount,
                tournaments.size(),
                formatMap,
                List.of("KnockoutScoringStrategy", "LeagueScoringStrategy", "BattleRoyaleScoringStrategy"),
                List.of("SingleEliminationGenerator", "RoundRobinGenerator", "BattleRoyaleLobbyGenerator"));
    }
}
