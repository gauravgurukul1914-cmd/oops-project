package com.campus.esports.exception;

import com.campus.esports.dto.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Global exception translator converting domain and validation errors into structured JSON responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles missing resource lookups (404 Not Found).
     *
     * @param ex exception instance
     * @return structured 404 error response
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Handles capacity and duplicate conflict errors (409 Conflict).
     *
     * @param ex conflict exception instance
     * @return structured 409 error response
     */
    @ExceptionHandler({TournamentFullException.class, DuplicateRegistrationException.class})
    public ResponseEntity<ApiErrorResponse> handleConflicts(RuntimeException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * Handles domain validation errors such as negative match scores or insufficient participants (400 Bad Request).
     *
     * @param ex validation or state exception
     * @return structured 400 error response
     */
    @ExceptionHandler({
        InvalidMatchResultException.class,
        InsufficientParticipantsException.class,
        IllegalArgumentException.class,
        IllegalStateException.class
    })
    public ResponseEntity<ApiErrorResponse> handleBadRequest(RuntimeException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Handles Jakarta Bean Validation failures on {@code @Valid} request bodies (400 Bad Request).
     *
     * @param ex Spring validation exception
     * @return structured 400 error response aggregating field errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        if (details.isBlank()) {
            details = "Validation failed for request payload.";
        }
        return build(HttpStatus.BAD_REQUEST, details);
    }

    /**
     * Handles malformed JSON or invalid polymorphic type discriminators (400 Bad Request).
     *
     * @param ex JSON parsing exception
     * @return structured 400 error response
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "Malformed request payload: " + ex.getMostSpecificCause().getMessage());
    }

    /**
     * Fallback handler for unexpected server errors (500 Internal Server Error).
     *
     * @param ex unexpected throwable
     * @return structured 500 error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error: " + ex.getMessage());
    }

    private ResponseEntity<ApiErrorResponse> build(HttpStatus status, String message) {
        ApiErrorResponse payload = new ApiErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message);
        return ResponseEntity.status(status).body(payload);
    }
}
