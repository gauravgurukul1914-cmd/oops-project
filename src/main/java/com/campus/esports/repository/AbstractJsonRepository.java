package com.campus.esports.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Shared generic base implementation of {@link Repository} backed by {@link JsonDataStore}.
 * Eliminates duplicate CRUD boilerplate across concrete repositories.
 *
 * @param <T> domain entity type
 */
public abstract class AbstractJsonRepository<T> implements Repository<T, String> {

    private final JsonDataStore dataStore;
    private final Function<T, String> idExtractor;

    /**
     * Constructs the repository bound to a shared {@link JsonDataStore}.
     *
     * @param dataStore   thread-safe JSON persistence store
     * @param idExtractor function extracting the entity identifier
     */
    protected AbstractJsonRepository(JsonDataStore dataStore, Function<T, String> idExtractor) {
        this.dataStore = Objects.requireNonNull(dataStore, "JsonDataStore must not be null.");
        this.idExtractor = Objects.requireNonNull(idExtractor, "idExtractor must not be null.");
    }

    /**
     * Returns the backing concurrent map for this entity type.
     *
     * @return backing map inside {@link JsonDataStore}
     */
    protected abstract Map<String, T> backingMap();

    /**
     * Returns the shared JSON persistence store.
     *
     * @return data store instance
     */
    protected JsonDataStore getDataStore() {
        return dataStore;
    }

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity, "Entity to save must not be null.");
        String id = idExtractor.apply(entity);
        return dataStore.writeAndPersist(() -> {
            backingMap().put(id, entity);
            return entity;
        });
    }

    @Override
    public Optional<T> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return dataStore.read(() -> Optional.ofNullable(backingMap().get(id.trim())));
    }

    @Override
    public List<T> findAll() {
        return dataStore.read(() -> new ArrayList<>(backingMap().values()));
    }

    @Override
    public boolean existsById(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return dataStore.read(() -> backingMap().containsKey(id.trim()));
    }

    @Override
    public void deleteById(String id) {
        if (id == null || id.isBlank()) {
            return;
        }
        dataStore.writeAndPersist(() -> {
            backingMap().remove(id.trim());
            return null;
        });
    }

    @Override
    public long count() {
        return dataStore.read(() -> (long) backingMap().size());
    }
}
