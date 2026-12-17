package com.campus.esports.strategy;

import com.campus.esports.model.BattleRoyaleMatch;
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
 * {@link ScoringStrategy} for Battle Royale survival lobbies.
 * Sums placement points and elimination points across lobbies, breaking ties by total kills then best placement.
 */
@Component
public class BattleRoyaleScoringStrategy implements ScoringStrategy {

    @Override
    public Map<String, Integer> computeStandings(List<Match> matches, List<Participant> participants) {
        Map<String, Integer> points = new HashMap<>();
        Map<String, Integer> totalKills = new HashMap<>();
        Map<String, Integer> bestPlacement = new HashMap<>();
        Map<String, String> names = new HashMap<>();

        for (Participant participant : participants) {
            points.put(participant.getId(), 0);
            totalKills.put(participant.getId(), 0);
            bestPlacement.put(participant.getId(), Integer.MAX_VALUE);
            names.put(participant.getId(), participant.getName());
        }

        for (Match match : matches) {
            if (!(match instanceof BattleRoyaleMatch brMatch) || match.getStatus() != MatchStatus.COMPLETED) {
                continue;
            }
            Map<String, Integer> placements = brMatch.getPlacements();
            Map<String, Integer> kills = brMatch.getKills();
            for (Participant participant : participants) {
                String pid = participant.getId();
                if (!placements.containsKey(pid)) {
                    continue;
                }
                points.merge(pid, brMatch.calculatePoints(pid), Integer::sum);
                totalKills.merge(pid, kills.getOrDefault(pid, 0), Integer::sum);
                int rank = placements.get(pid);
                if (rank > 0) {
                    bestPlacement.merge(pid, rank, Math::min);
                }
            }
        }

        List<String> sortedIds = participants.stream()
                .map(Participant::getId)
                .sorted(Comparator
                        .<String>comparingInt(id -> points.getOrDefault(id, 0)).reversed()
                        .thenComparing(Comparator.<String>comparingInt(
                                id -> totalKills.getOrDefault(id, 0)).reversed())
                        .thenComparingInt(id -> bestPlacement.getOrDefault(id, Integer.MAX_VALUE))
                        .thenComparing(id -> names.getOrDefault(id, ""), String.CASE_INSENSITIVE_ORDER))
                .toList();

        Map<String, Integer> ordered = new LinkedHashMap<>();
        for (String id : sortedIds) {
            ordered.put(id, points.getOrDefault(id, 0));
        }
        return ordered;
    }
}
