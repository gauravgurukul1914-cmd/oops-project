package com.campus.esports.strategy;

import com.campus.esports.model.Match;
import com.campus.esports.model.Participant;

import java.util.List;
import java.util.Map;

/**
 * Strategy contract for computing ordered tournament standings from polymorphic matches and participants.
 */
public interface ScoringStrategy {

    /**
     * Computes ordered standings mapping participant ID to cumulative tournament score.
     *
     * @param matches      all matches associated with the tournament
     * @param participants all participants enrolled in the tournament
     * @return ordered map from {@code participantId} to total score (highest rank first)
     */
    Map<String, Integer> computeStandings(List<Match> matches, List<Participant> participants);
}
