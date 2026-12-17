package com.campus.esports.dto;

import com.campus.esports.model.Participant;
import com.campus.esports.model.SoloPlayer;
import com.campus.esports.model.Squad;

import java.time.Instant;
import java.util.List;

/**
 * Unified API response projection for polymorphic {@link Participant} subtypes.
 *
 * @param id           participant identifier
 * @param type         {@code SOLO} or {@code SQUAD}
 * @param name         display name
 * @param contactEmail verified contact email
 * @param department   academic department
 * @param registeredAt registration timestamp
 * @param rosterSize   number of active competitors
 * @param gamerTag     solo gamer tag (null for squads)
 * @param studentId    solo campus student id (null for squads)
 * @param rankTier     solo rank tier (null for squads)
 * @param teamTag      squad short tag (null for solo players)
 * @param captainName  squad captain name (null for solo players)
 * @param memberNames  squad roster list (empty for solo players)
 * @param maxSize      squad max capacity (null for solo players)
 */
public record ParticipantResponse(
        String id,
        String type,
        String name,
        String contactEmail,
        String department,
        Instant registeredAt,
        int rosterSize,
        String gamerTag,
        String studentId,
        String rankTier,
        String teamTag,
        String captainName,
        List<String> memberNames,
        Integer maxSize) {

    /**
     * Converts a polymorphic {@link Participant} into a flat {@link ParticipantResponse} record.
     *
     * @param participant domain entity
     * @return API response DTO
     */
    public static ParticipantResponse from(Participant participant) {
        return switch (participant) {
            case SoloPlayer solo -> new ParticipantResponse(
                    solo.getId(),
                    solo.getParticipantType(),
                    solo.getName(),
                    solo.getContactEmail(),
                    solo.getDepartment(),
                    solo.getRegisteredAt(),
                    solo.getRosterSize(),
                    solo.getGamerTag(),
                    solo.getStudentId(),
                    solo.getRankTier(),
                    null,
                    null,
                    List.of(),
                    null);
            case Squad squad -> new ParticipantResponse(
                    squad.getId(),
                    squad.getParticipantType(),
                    squad.getName(),
                    squad.getContactEmail(),
                    squad.getDepartment(),
                    squad.getRegisteredAt(),
                    squad.getRosterSize(),
                    null,
                    null,
                    null,
                    squad.getTeamTag(),
                    squad.getCaptainName(),
                    squad.getMemberNames(),
                    squad.getMaxSize());
            default -> throw new IllegalStateException("Unsupported Participant subtype: " + participant.getClass());
        };
    }
}
