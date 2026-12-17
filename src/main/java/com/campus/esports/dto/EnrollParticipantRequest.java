package com.campus.esports.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for enrolling an existing participant into a tournament.
 *
 * @param participantId existing participant identifier
 */
public record EnrollParticipantRequest(
        @NotBlank(message = "Participant ID is required.") String participantId) {
}
