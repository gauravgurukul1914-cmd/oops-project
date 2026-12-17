package com.campus.esports.dto;

import java.time.Instant;

/**
 * Standardized JSON error payload returned by {@code GlobalExceptionHandler}.
 *
 * @param timestamp UTC time the error occurred
 * @param status    HTTP status code
 * @param error     HTTP reason phrase
 * @param message   human-readable diagnostic message
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message) {
}
