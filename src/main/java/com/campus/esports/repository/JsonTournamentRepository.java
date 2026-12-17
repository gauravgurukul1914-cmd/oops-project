package com.campus.esports.repository;

import com.campus.esports.model.Tournament;
import org.springframework.stereotype.Repository;

import java.util.Map;

/**
 * Thread-safe JSON-backed repository for {@link Tournament} entities.
 */
@Repository
public class JsonTournamentRepository extends AbstractJsonRepository<Tournament> {

    /**
     * Constructs the tournament repository backed by {@link JsonDataStore}.
     *
     * @param dataStore thread-safe JSON persistence store
     */
    public JsonTournamentRepository(JsonDataStore dataStore) {
        super(dataStore, Tournament::getId);
    }

    @Override
    protected Map<String, Tournament> backingMap() {
        return getDataStore().tournamentsMap();
    }
}
