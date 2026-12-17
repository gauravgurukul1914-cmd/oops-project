package com.campus.esports.strategy;

import com.campus.esports.exception.InsufficientParticipantsException;
import com.campus.esports.model.LeagueMatch;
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
 * {@link BracketGenerator} producing a complete single round-robin schedule using the circle pairing algorithm.
 */
@Component
public class RoundRobinGenerator implements BracketGenerator {

    @Override
    public List<Match> generateSchedule(Tournament tournament, List<Participant> participants) {
        if (participants == null || participants.size() < 2) {
            throw new InsufficientParticipantsException(
                    "Round-robin league generation requires at least 2 enrolled participants.");
        }

        List<String> rotation = new ArrayList<>();
        for (Participant participant : participants) {
            rotation.add(participant.getId());
        }
        if (rotation.size() % 2 != 0) {
            rotation.add(null); // Virtual bye slot for odd participant counts
        }

        int totalSlots = rotation.size();
        int totalRounds = totalSlots - 1;
        int matchesPerRound = totalSlots / 2;

        List<Match> matches = new ArrayList<>();
        Instant baseTime = Instant.now().plus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MINUTES);
        int matchSequence = 0;

        for (int round = 1; round <= totalRounds; round++) {
            for (int i = 0; i < matchesPerRound; i++) {
                String homeId = rotation.get(i);
                String awayId = rotation.get(totalSlots - 1 - i);
                if (homeId != null && awayId != null) {
                    matches.add(new LeagueMatch(
                            "M-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                            tournament.getId(),
                            round,
                            MatchStatus.SCHEDULED,
                            baseTime.plus(matchSequence * 30L, ChronoUnit.MINUTES),
                            null,
                            homeId,
                            awayId,
                            0,
                            0,
                            true));
                    matchSequence++;
                }
            }

            // Rotate all elements except index 0 clockwise
            String last = rotation.remove(totalSlots - 1);
            rotation.add(1, last);
        }

        return matches;
    }
}
