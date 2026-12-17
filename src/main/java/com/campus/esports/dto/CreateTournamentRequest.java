package com.campus.esports.dto;

import com.campus.esports.model.TournamentFormat;
import com.campus.esports.model.TournamentStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Request payload for creating a new campus esports tournament.
 *
 * @param title           tournament display name
 * @param gameTitle       esports game title
 * @param formatType      tournament competition format
 * @param maxParticipants maximum participant capacity (2..128)
 * @param registrationFee non-negative entry fee
 * @param prizePool       non-negative prize pool
 * @param status          optional initial status (defaults to {@code REGISTRATION_OPEN})
 */
public record CreateTournamentRequest(
        @NotBlank(message = "Tournament title is required.") String title,
        @NotBlank(message = "Game title is required.") String gameTitle,
        @NotNull(message = "Format type is required.") TournamentFormat formatType,
        @Min(value = 2, message = "Maximum participants must be at least 2.")
        @Max(value = 128, message = "Maximum participants cannot exceed 128.") int maxParticipants,
        @PositiveOrZero(message = "Registration fee cannot be negative.") double registrationFee,
        @PositiveOrZero(message = "Prize pool cannot be negative.") double prizePool,
        TournamentStatus status) {
}
