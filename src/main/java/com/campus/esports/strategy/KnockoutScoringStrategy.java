package com.campus.esports.strategy;

import com.campus.esports.model.KnockoutMatch;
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
 * {@link ScoringStrategy} for single-elimination knockout brackets.
 * Ranks participants by progression points (1 point per bracket victory) and deepest round reached.
 */
@Component
public class KnockoutScoringStrategy implements ScoringStrategy {

    @Override
    public Map<String, Integer> computeStandings(List<Match> matches, List<Participant> participants) {
        Map<String, Integer> pointsByParticipant = new HashMap<>();
        Map<String, Integer> deepestRoundByParticipant = new HashMap<>();
        Map<String, String> nameByParticipant = new HashMap<>();

        for (Participant participant : participants) {
            pointsByParticipant.put(participant.getId(), 0);
            deepestRoundByParticipant.put(participant.getId(), 0);
            nameByParticipant.put(participant.getId(), participant.getName());
        }

        for (Match match : matches) {
            if (!(match instanceof KnockoutMatch)) {
                continue;
            }
            for (String pid : match.getParticipantIds()) {
                deepestRoundByParticipant.merge(pid, match.getRoundNumber(), Math::max);
                if (match.getStatus() == MatchStatus.COMPLETED) {
                    pointsByParticipant.merge(pid, match.calculatePoints(pid), Integer::sum);
                }
            }
        }

        List<String> sortedIds = participants.stream()
                .map(Participant::getId)
                .sorted(Comparator
                        .<String>comparingInt(id -> pointsByParticipant.getOrDefault(id, 0)).reversed()
                        .thenComparing(Comparator.<String>comparingInt(
                                id -> deepestRoundByParticipant.getOrDefault(id, 0)).reversed())
                        .thenComparing(id -> nameByParticipant.getOrDefault(id, ""), String.CASE_INSENSITIVE_ORDER))
                .toList();

        Map<String, Integer> ordered = new LinkedHashMap<>();
        for (String id : sortedIds) {
            ordered.put(id, pointsByParticipant.getOrDefault(id, 0));
        }
        return ordered;
    }
}
