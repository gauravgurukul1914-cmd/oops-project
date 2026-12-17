package com.campus.esports.strategy;

import com.campus.esports.exception.InsufficientParticipantsException;
import com.campus.esports.model.KnockoutMatch;
import com.campus.esports.model.Match;
import com.campus.esports.model.MatchStatus;
import com.campus.esports.model.Participant;
import com.campus.esports.model.Tournament;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * {@link BracketGenerator} for single-elimination knockout brackets.
 * Supports any participant count &gt;= 2 by awarding top-seed Round 1 byes when the count is not a power of two.
 */
@Component
public class SingleEliminationGenerator implements BracketGenerator {

    @Override
    public List<Match> generateSchedule(Tournament tournament, List<Participant> participants) {
        if (participants == null || participants.size() < 2) {
            throw new InsufficientParticipantsException(
                    "Knockout bracket generation requires at least 2 enrolled participants.");
        }

        int n = participants.size();
        int prevPow2 = Integer.highestOneBit(n);
        int matchesInRoundOne = (n == prevPow2) ? (n / 2) : (n - prevPow2);
        int byeCount = n - (2 * matchesInRoundOne);

        List<Match> matches = new ArrayList<>();
        Instant baseTime = Instant.now().plus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MINUTES);

        for (int i = 0; i < matchesInRoundOne; i++) {
            Participant pA = participants.get(byeCount + (2 * i));
            Participant pB = participants.get(byeCount + (2 * i) + 1);
            matches.add(new KnockoutMatch(
                    "M-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                    tournament.getId(),
                    1,
                    MatchStatus.SCHEDULED,
                    baseTime.plus(i * 45L, ChronoUnit.MINUTES),
                    null,
                    pA.getId(),
                    pB.getId(),
                    0,
                    0,
                    3));
        }

        return matches;
    }
}
