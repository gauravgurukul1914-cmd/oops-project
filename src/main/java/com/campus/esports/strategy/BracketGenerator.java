package com.campus.esports.strategy;

import com.campus.esports.model.Match;
import com.campus.esports.model.Participant;
import com.campus.esports.model.Tournament;

import java.util.List;

/**
 * Strategy contract for generating a tournament's match schedule or bracket.
 */
public interface BracketGenerator {

    /**
     * Generates initial polymorphic {@link Match} entities for the given tournament and roster.
     *
     * @param tournament   parent tournament entity
     * @param participants enrolled participants
     * @return list of newly created scheduled matches
     */
    List<Match> generateSchedule(Tournament tournament, List<Participant> participants);
}
