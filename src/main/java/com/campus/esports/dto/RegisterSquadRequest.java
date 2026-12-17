package com.campus.esports.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Registration request DTO for a {@code SQUAD} team competitor.
 *
 * @param name         squad display name
 * @param contactEmail captain or squad email address
 * @param department   primary academic department
 * @param teamTag      short 2-10 character team tag
 * @param captainName  designated squad captain
 * @param memberNames  list of roster members
 * @param maxSize      maximum allowed roster size
 */
public record RegisterSquadRequest(
        @NotBlank(message = "Squad name is required.") String name,
        @NotBlank(message = "Contact email is required.")
        @Email(message = "Contact email must be valid.") String contactEmail,
        @NotBlank(message = "Department is required.") String department,
        @NotBlank(message = "Team tag is required.")
        @Size(min = 2, max = 10, message = "Team tag must be 2-10 characters.") String teamTag,
        @NotBlank(message = "Captain name is required.") String captainName,
        @NotEmpty(message = "Squad members list must not be empty.") List<String> memberNames,
        @Min(value = 2, message = "Max squad size must be at least 2.")
        @Max(value = 12, message = "Max squad size cannot exceed 12.") int maxSize)
        implements RegisterParticipantRequest {
}
