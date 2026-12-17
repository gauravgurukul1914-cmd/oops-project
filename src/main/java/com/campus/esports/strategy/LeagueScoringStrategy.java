package com.campus.esports.strategy;

import com.campus.esports.model.LeagueMatch;
import com.campus.esports.model.Match;
import com.campus.esports.model.MatchStatus;
import com.campus.esports.model.Participant;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * {@link ScoringStrategy} for round-robin leagues.
 * Awards Win = 3, Draw = 1, Loss = 0 and breaks ties by score differential then goals/rounds scored.
 */
@Component
public class LeagueScoringStrategy implements ScoringStrategy {

    @Override
    public Map<String, Integer> computeStandings(List<Match> matches, List<Participant> participants) {
        Map<String, Integer> points = new HashMap<>();
        Map<String, Integer> scoreDiff = new HashMap<>();
        Map<String, Integer> scoreFor = new HashMap<>();
        Map<String, String> names = new HashMap<>();

        for (Participant participant : participants) {
            points.put(participant.getId(), 0);
            scoreDiff.put(participant.getId(), 0);
            scoreFor.put(participant.getId(), 0);
            names.put(participant.getId(), participant.getName());
        }

        for (Match match : matches) {
            if (!(match instanceof LeagueMatch leagueMatch) || match.getStatus() != MatchStatus.COMPLETED) {
                continue;
            }
            String idA = leagueMatch.getParticipantAId();
            String idB = leagueMatch.getParticipantBId();
            int sA = leagueMatch.getScoreA();
            int sB = leagueMatch.getScoreB();

            points.merge(idA, leagueMatch.calculatePoints(idA), Integer::sum);
            points.merge(idB, leagueMatch.calculatePoints(idB), Integer::sum);

            scoreFor.merge(idA, sA, Integer::sum);
            scoreFor.merge(idB, sB, Integer::sum);

            scoreDiff.merge(idA, sA - sB, Integer::sum);
            scoreDiff.merge(idB, sB - sA, Integer::sum);
        }

        List<String> sortedIds = participants.stream()
                .map(Participant::getId)
                .sorted(Comparator
                        .<String>comparingInt(id -> points.getOrDefault(id, 0)).reversed()
                        .thenComparing(Comparator.<String>comparingInt(
                                id -> scoreDiff.getOrDefault(id, 0)).reversed())
                        .thenComparing(Comparator.<String>comparingInt(
                                id -> scoreFor.getOrDefault(id, 0)).reversed())
                        .thenComparing(id -> names.getOrDefault(id, ""), String.CASE_INSENSITIVE_ORDER))
                .toList();

        Map<String, Integer> ordered = new LinkedHashMap<>();
        for (String id : sortedIds) {
            ordered.put(id, points.getOrDefault(id, 0));
        }
        return ordered;
    }
}
