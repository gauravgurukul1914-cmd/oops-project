package com.campus.esports.repository;

import com.campus.esports.model.Participant;
import org.springframework.stereotype.Repository;

import java.util.Map;

/**
 * Thread-safe JSON-backed repository for polymorphic {@link Participant} entities.
 */
@Repository
public class JsonParticipantRepository extends AbstractJsonRepository<Participant> {

    /**
     * Constructs the participant repository backed by {@link JsonDataStore}.
     *
     * @param dataStore thread-safe JSON persistence store
     */
    public JsonParticipantRepository(JsonDataStore dataStore) {
        super(dataStore, Participant::getId);
    }

    @Override
    protected Map<String, Participant> backingMap() {
        return getDataStore().participantsMap();
    }
}
