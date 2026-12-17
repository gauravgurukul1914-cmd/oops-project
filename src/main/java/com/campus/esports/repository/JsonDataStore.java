package com.campus.esports.repository;

import com.campus.esports.config.StorageProperties;
import com.campus.esports.model.Match;
import com.campus.esports.model.Participant;
import com.campus.esports.model.Tournament;
import org.springframework.stereotype.Component;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

/**
 * Thread-safe in-memory store synchronized with a persistent JSON file ({@code data/store.json}).
 * Uses Jackson polymorphic typing via {@link StoreSnapshot} and atomic file replacement on writes.
 */
@Component
public class JsonDataStore {

    private final Path storagePath;
    private final JsonMapper jsonMapper;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    private final Map<String, Tournament> tournaments = new ConcurrentHashMap<>();
    private final Map<String, Participant> participants = new ConcurrentHashMap<>();
    private final Map<String, Match> matches = new ConcurrentHashMap<>();

    /**
     * Initializes the store from the configured storage path.
     *
     * @param storageProperties storage path configuration
     */
    public JsonDataStore(StorageProperties storageProperties) {
        this.storagePath = Paths.get(storageProperties.getFile()).toAbsolutePath().normalize();
        this.jsonMapper = JsonMapper.builder()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .build();
        loadFromDisk();
    }

    /**
     * Executes a read operation under a shared read lock.
     *
     * @param action read lambda
     * @param <R>    return type
     * @return action result
     */
    public <R> R read(Supplier<R> action) {
        lock.readLock().lock();
        try {
            return action.get();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Executes a mutation under an exclusive write lock and flushes the snapshot to disk.
     *
     * @param action write lambda
     * @param <R>    return type
     * @return action result
     */
    public <R> R writeAndPersist(Supplier<R> action) {
        lock.writeLock().lock();
        try {
            R result = action.get();
            persistLocked();
            return result;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Returns whether all entity collections are currently empty.
     *
     * @return {@code true} if no tournaments, participants, or matches exist
     */
    public boolean isEmpty() {
        return read(() -> tournaments.isEmpty() && participants.isEmpty() && matches.isEmpty());
    }

    /**
     * Exposes the tournament backing map for repository access inside store locks.
     *
     * @return tournaments map
     */
    Map<String, Tournament> tournamentsMap() {
        return tournaments;
    }

    /**
     * Exposes the participant backing map for repository access inside store locks.
     *
     * @return participants map
     */
    Map<String, Participant> participantsMap() {
        return participants;
    }

    /**
     * Exposes the match backing map for repository access inside store locks.
     *
     * @return matches map
     */
    Map<String, Match> matchesMap() {
        return matches;
    }

    private void loadFromDisk() {
        lock.writeLock().lock();
        try {
            if (!Files.exists(storagePath) || Files.size(storagePath) == 0L) {
                return;
            }
            StoreSnapshot snapshot = jsonMapper.readValue(storagePath.toFile(), StoreSnapshot.class);
            if (snapshot == null) {
                return;
            }
            tournaments.clear();
            participants.clear();
            matches.clear();

            for (Tournament tournament : snapshot.getTournaments()) {
                tournaments.put(tournament.getId(), tournament);
            }
            for (Participant participant : snapshot.getParticipants()) {
                participants.put(participant.getId(), participant);
            }
            for (Match match : snapshot.getMatches()) {
                matches.put(match.getId(), match);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load JSON store from " + storagePath, ex);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void persistLocked() {
        try {
            Path parent = storagePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            StoreSnapshot snapshot = new StoreSnapshot(
                    new ArrayList<>(tournaments.values()),
                    new ArrayList<>(participants.values()),
                    new ArrayList<>(matches.values()));

            Path tempFile = Files.createTempFile(parent != null ? parent : Paths.get("."), "store-", ".tmp");
            jsonMapper.writeValue(tempFile.toFile(), snapshot);
            try {
                Files.move(tempFile, storagePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tempFile, storagePath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to persist JSON store to " + storagePath, ex);
        }
    }
}
