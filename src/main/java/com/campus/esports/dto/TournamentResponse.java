package com.campus.esports.dto;

import com.campus.esports.model.Tournament;
import com.campus.esports.model.TournamentFormat;
import com.campus.esports.model.TournamentStatus;

import java.util.List;

/**
 * Summary projection of a {@link Tournament} entity.
 *
 * @param id              tournament identifier
 * @param title           display title
 * @param gameTitle       esports title
 * @param formatType      format enum
 * @param maxParticipants slot capacity
 * @param enrolledCount   current enrolled participants
 * @param matchCount      total scheduled matches
 * @param status          lifecycle status
 * @param registrationFee entry fee
 * @param prizePool       total prize pool
 * @param participantIds  defensive copy of enrolled participant IDs
 * @param matchIds        defensive copy of match IDs
 */
public record TournamentResponse(
        String id,
        String title,
        String gameTitle,
        TournamentFormat formatType,
        int maxParticipants,
        int enrolledCount,
        int matchCount,
        TournamentStatus status,
        double registrationFee,
        double prizePool,
        List<String> participantIds,
        List<String> matchIds) {

    /**
     * Converts a {@link Tournament} domain entity into a {@link TournamentResponse} DTO.
     *
     * @param tournament domain entity
     * @return API response DTO
     */
    public static TournamentResponse from(Tournament tournament) {
        return new TournamentResponse(
                tournament.getId(),
                tournament.getTitle(),
                tournament.getGameTitle(),
                tournament.getFormatType(),
                tournament.getMaxParticipants(),
                tournament.getParticipantIds().size(),
                tournament.getMatchIds().size(),
                tournament.getStatus(),
                tournament.getRegistrationFee(),
                tournament.getPrizePool(),
                tournament.getParticipantIds(),
                tournament.getMatchIds());
    }
}
