package com.campus.esports.repository;

import com.campus.esports.model.Match;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Thread-safe JSON-backed repository for polymorphic {@link Match} entities.
 */
@Repository
public class JsonMatchRepository extends AbstractJsonRepository<Match> {

    /**
     * Constructs the match repository backed by {@link JsonDataStore}.
     *
     * @param dataStore thread-safe JSON persistence store
     */
    public JsonMatchRepository(JsonDataStore dataStore) {
        super(dataStore, Match::getId);
    }

    @Override
    protected Map<String, Match> backingMap() {
        return getDataStore().matchesMap();
    }

    /**
     * Finds all matches belonging to a specific tournament.
     *
     * @param tournamentId parent tournament id
     * @return list of matching matches
     */
    public List<Match> findByTournamentId(String tournamentId) {
        if (tournamentId == null || tournamentId.isBlank()) {
            return List.of();
        }
        String trimmed = tournamentId.trim();
        return getDataStore().read(() -> backingMap().values().stream()
                .filter(match -> trimmed.equals(match.getTournamentId()))
                .toList());
    }

    /**
     * Saves all supplied matches in a single atomic persistence flush.
     *
     * @param matches list of matches to persist
     * @return persisted matches
     */
    public List<Match> saveAll(List<Match> matches) {
        return getDataStore().writeAndPersist(() -> {
            for (Match match : matches) {
                backingMap().put(match.getId(), match);
            }
            return List.copyOf(matches);
        });
    }

    /**
     * Deletes all matches belonging to a tournament in a single atomic flush.
     *
     * @param tournamentId parent tournament id
     */
    public void deleteByTournamentId(String tournamentId) {
        if (tournamentId == null || tournamentId.isBlank()) {
            return;
        }
        String trimmed = tournamentId.trim();
        getDataStore().writeAndPersist(() -> {
            backingMap().entrySet().removeIf(entry -> trimmed.equals(entry.getValue().getTournamentId()));
            return null;
        });
    }
}
