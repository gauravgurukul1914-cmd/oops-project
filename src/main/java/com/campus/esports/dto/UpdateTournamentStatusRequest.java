package com.campus.esports.dto;

import com.campus.esports.model.TournamentStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload to transition a tournament lifecycle status.
 *
 * @param status target lifecycle status
 */
public record UpdateTournamentStatusRequest(
        @NotNull(message = "Target status is required.") TournamentStatus status) {
}
