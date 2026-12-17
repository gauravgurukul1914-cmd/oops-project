package com.campus.esports.service;

import com.campus.esports.dto.ParticipantResponse;
import com.campus.esports.dto.RegisterParticipantRequest;
import com.campus.esports.dto.RegisterSoloPlayerRequest;
import com.campus.esports.dto.RegisterSquadRequest;
import com.campus.esports.exception.DuplicateRegistrationException;
import com.campus.esports.exception.ResourceNotFoundException;
import com.campus.esports.model.Participant;
import com.campus.esports.model.SoloPlayer;
import com.campus.esports.model.Squad;
import com.campus.esports.model.Tournament;
import com.campus.esports.repository.JsonParticipantRepository;
import com.campus.esports.repository.JsonTournamentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Application service managing polymorphic registration and retrieval of {@link SoloPlayer}
 * and {@link Squad} participants.
 */
@Service
public class ParticipantService {

    private final JsonParticipantRepository participantRepository;
    private final JsonTournamentRepository tournamentRepository;

    /**
     * Constructs the participant service.
     *
     * @param participantRepository participant persistence repository
     * @param tournamentRepository  tournament repository for cascade unenrollment
     */
    public ParticipantService(
            JsonParticipantRepository participantRepository,
            JsonTournamentRepository tournamentRepository) {
        this.participantRepository = participantRepository;
        this.tournamentRepository = tournamentRepository;
    }

    /**
     * Registers either a {@link SoloPlayer} or a {@link Squad} from a polymorphic request DTO.
     *
     * @param request polymorphic registration payload
     * @return registered participant response
     */
    public ParticipantResponse register(RegisterParticipantRequest request) {
        List<Participant> existing = participantRepository.findAll();

        Participant participant = switch (request) {
            case RegisterSoloPlayerRequest solo -> {
                boolean duplicateStudent = existing.stream()
                        .filter(SoloPlayer.class::isInstance)
                        .map(SoloPlayer.class::cast)
                        .anyMatch(p -> p.getStudentId().equalsIgnoreCase(solo.studentId().trim()));
                if (duplicateStudent) {
                    throw new DuplicateRegistrationException(
                            "A solo player with student ID '" + solo.studentId().trim() + "' is already registered.");
                }
                yield new SoloPlayer(
                        "PL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                        solo.name(),
                        solo.contactEmail(),
                        solo.department(),
                        Instant.now(),
                        solo.gamerTag(),
                        solo.studentId(),
                        solo.rankTier());
            }
            case RegisterSquadRequest squad -> {
                boolean duplicateTag = existing.stream()
                        .filter(Squad.class::isInstance)
                        .map(Squad.class::cast)
                        .anyMatch(s -> s.getTeamTag().equalsIgnoreCase(squad.teamTag().trim()));
                if (duplicateTag) {
                    throw new DuplicateRegistrationException(
                            "A squad with team tag '" + squad.teamTag().trim().toUpperCase() + "' already exists.");
                }
                yield new Squad(
                        "SQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                        squad.name(),
                        squad.contactEmail(),
                        squad.department(),
                        Instant.now(),
                        squad.teamTag(),
                        squad.captainName(),
                        squad.memberNames(),
                        squad.maxSize());
            }
        };

        participant.validateEligibility();
        Participant saved = participantRepository.save(participant);
        return ParticipantResponse.from(saved);
    }

    /**
     * Lists registered participants, optionally filtered by type ({@code SOLO} or {@code SQUAD}).
     *
     * @param type optional participant type filter
     * @return sorted participant list
     */
    public List<ParticipantResponse> listParticipants(String type) {
        return participantRepository.findAll().stream()
                .filter(p -> type == null || type.isBlank()
                        || p.getParticipantType().equalsIgnoreCase(type.trim()))
                .sorted(Comparator.comparing(Participant::getRegisteredAt).reversed())
                .map(ParticipantResponse::from)
                .toList();
    }

    /**
     * Retrieves a participant by ID.
     *
     * @param id participant identifier
     * @return participant DTO
     */
    public ParticipantResponse getParticipant(String id) {
        Participant participant = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + id));
        return ParticipantResponse.from(participant);
    }

    /**
     * Deletes a participant and removes their enrollment from open tournaments.
     *
     * @param id participant identifier
     */
    public void deleteParticipant(String id) {
        if (!participantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Participant not found: " + id);
        }
        for (Tournament tournament : tournamentRepository.findAll()) {
            if (tournament.getParticipantIds().contains(id)) {
                tournament.removeParticipant(id);
                tournamentRepository.save(tournament);
            }
        }
        participantRepository.deleteById(id);
    }

    /**
     * Builds a lookup map of participant ID to display name for DTO hydration.
     *
     * @return map of participantId -> display name
     */
    public Map<String, String> buildParticipantNameMap() {
        return participantRepository.findAll().stream()
                .collect(Collectors.toMap(Participant::getId, Participant::getName, (a, b) -> a));
    }
}
