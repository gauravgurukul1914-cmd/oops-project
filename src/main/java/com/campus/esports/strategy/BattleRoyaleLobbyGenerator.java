package com.campus.esports.strategy;

import com.campus.esports.exception.InsufficientParticipantsException;
import com.campus.esports.model.BattleRoyaleMatch;
import com.campus.esports.model.Match;
import com.campus.esports.model.MatchStatus;
import com.campus.esports.model.Participant;
import com.campus.esports.model.Tournament;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * {@link BracketGenerator} creating multi-game Battle Royale lobby fixtures seeded with all tournament entrants.
 */
@Component
public class BattleRoyaleLobbyGenerator implements BracketGenerator {

    private static final int DEFAULT_LOBBY_GAMES = 2;

    @Override
    public List<Match> generateSchedule(Tournament tournament, List<Participant> participants) {
        if (participants == null || participants.size() < 2) {
            throw new InsufficientParticipantsException(
                    "Battle Royale lobby generation requires at least 2 enrolled participants.");
        }

        Map<String, Integer> initialPlacements = new LinkedHashMap<>();
        Map<String, Integer> initialKills = new LinkedHashMap<>();
        for (Participant participant : participants) {
            initialPlacements.put(participant.getId(), 0);
            initialKills.put(participant.getId(), 0);
        }

        String codePrefix = tournament.getId().replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (codePrefix.length() > 6) {
            codePrefix = codePrefix.substring(0, 6);
        }

        List<Match> lobbies = new ArrayList<>();
        Instant baseTime = Instant.now().plus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MINUTES);

        for (int game = 1; game <= DEFAULT_LOBBY_GAMES; game++) {
            lobbies.add(new BattleRoyaleMatch(
                    "M-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                    tournament.getId(),
                    game,
                    MatchStatus.SCHEDULED,
                    baseTime.plus((game - 1) * 90L, ChronoUnit.MINUTES),
                    null,
                    "BR-" + codePrefix + "-G" + game,
                    initialPlacements,
                    initialKills));
        }

        return lobbies;
    }
}
