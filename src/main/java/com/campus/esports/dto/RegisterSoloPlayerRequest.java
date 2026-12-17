package com.campus.esports.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Registration request DTO for a {@code SOLO} competitor.
 *
 * @param name         student full name
 * @param contactEmail valid email address
 * @param department   academic department
 * @param gamerTag     in-game handle
 * @param studentId    campus roll number / student id
 * @param rankTier     competitive skill rank
 */
public record RegisterSoloPlayerRequest(
        @NotBlank(message = "Player name is required.") String name,
        @NotBlank(message = "Contact email is required.")
        @Email(message = "Contact email must be valid.") String contactEmail,
        @NotBlank(message = "Department is required.") String department,
        @NotBlank(message = "Gamer tag is required.") String gamerTag,
        @NotBlank(message = "Student ID is required.") String studentId,
        @NotBlank(message = "Rank tier is required.") String rankTier)
        implements RegisterParticipantRequest {
}
