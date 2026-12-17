package com.campus.esports.repository;

import com.campus.esports.model.Match;
import com.campus.esports.model.Participant;
import com.campus.esports.model.Tournament;

import java.util.ArrayList;
import java.util.List;

/**
 * Root JSON serialization container holding all tournaments, polymorphic participants,
 * and polymorphic matches persisted in {@code store.json}.
 */
public class StoreSnapshot {

    private List<Tournament> tournaments = new ArrayList<>();
    private List<Participant> participants = new ArrayList<>();
    private List<Match> matches = new ArrayList<>();

    /**
     * Default constructor required by Jackson.
     */
    public StoreSnapshot() {
    }

    /**
     * Constructs a snapshot with copied collection state.
     *
     * @param tournaments  list of tournaments
     * @param participants list of polymorphic participants
     * @param matches      list of polymorphic matches
     */
    public StoreSnapshot(List<Tournament> tournaments, List<Participant> participants, List<Match> matches) {
        setTournaments(tournaments);
        setParticipants(participants);
        setMatches(matches);
    }

    /**
     * Returns persisted tournaments.
     *
     * @return tournament list
     */
    public List<Tournament> getTournaments() {
        return tournaments;
    }

    /**
     * Sets persisted tournaments.
     *
     * @param tournaments tournament list
     */
    public void setTournaments(List<Tournament> tournaments) {
        this.tournaments = tournaments != null ? new ArrayList<>(tournaments) : new ArrayList<>();
    }

    /**
     * Returns persisted polymorphic participants.
     *
     * @return participant list
     */
    public List<Participant> getParticipants() {
        return participants;
    }

    /**
     * Sets persisted polymorphic participants.
     *
     * @param participants participant list
     */
    public void setParticipants(List<Participant> participants) {
        this.participants = participants != null ? new ArrayList<>(participants) : new ArrayList<>();
    }

    /**
     * Returns persisted polymorphic matches.
     *
     * @return match list
     */
    public List<Match> getMatches() {
        return matches;
    }

    /**
     * Sets persisted polymorphic matches.
     *
     * @param matches match list
     */
    public void setMatches(List<Match> matches) {
        this.matches = matches != null ? new ArrayList<>(matches) : new ArrayList<>();
    }
}
