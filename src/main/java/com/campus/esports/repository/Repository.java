package com.campus.esports.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic persistence contract abstracting CRUD operations over domain entities.
 *
 * @param <T>  entity type managed by the repository
 * @param <ID> identifier type
 */
public interface Repository<T, ID> {

    /**
     * Persists a new entity or updates an existing entity with the same identifier.
     *
     * @param entity entity instance to save
     * @return the persisted entity
     */
    T save(T entity);

    /**
     * Retrieves an entity by its unique identifier.
     *
     * @param id entity identifier
     * @return optional containing the entity if found
     */
    Optional<T> findById(ID id);

    /**
     * Returns all stored entities.
     *
     * @return list of all entities
     */
    List<T> findAll();

    /**
     * Checks whether an entity exists for the given identifier.
     *
     * @param id entity identifier
     * @return {@code true} if present
     */
    boolean existsById(ID id);

    /**
     * Deletes an entity by its identifier if it exists.
     *
     * @param id entity identifier
     */
    void deleteById(ID id);

    /**
     * Returns the total number of stored entities.
     *
     * @return entity count
     */
    long count();
}
