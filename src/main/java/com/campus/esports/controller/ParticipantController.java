package com.campus.esports.controller;

import com.campus.esports.dto.ParticipantResponse;
import com.campus.esports.dto.RegisterParticipantRequest;
import com.campus.esports.service.ParticipantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Thin REST controller managing polymorphic {@code SoloPlayer} and {@code Squad} registration.
 */
@RestController
@RequestMapping("/api/participants")
public class ParticipantController {

    private final ParticipantService participantService;

    /**
     * Constructs the participant controller.
     *
     * @param participantService participant service
     */
    public ParticipantController(ParticipantService participantService) {
        this.participantService = participantService;
    }

    /**
     * Lists registered participants optionally filtered by type ({@code SOLO} or {@code SQUAD}).
     *
     * @param type optional type filter
     * @return list of participants
     */
    @GetMapping
    public ResponseEntity<List<ParticipantResponse>> listParticipants(
            @RequestParam(required = false) String type) {
        return ResponseEntity.ok(participantService.listParticipants(type));
    }

    /**
     * Registers a new {@code SoloPlayer} or {@code Squad}.
     *
     * @param request polymorphic registration request
     * @return created participant response
     */
    @PostMapping
    public ResponseEntity<ParticipantResponse> registerParticipant(
            @Valid @RequestBody RegisterParticipantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(participantService.register(request));
    }

    /**
     * Retrieves a participant by identifier.
     *
     * @param id participant identifier
     * @return participant DTO
     */
    @GetMapping("/{id}")
    public ResponseEntity<ParticipantResponse> getParticipant(@PathVariable String id) {
        return ResponseEntity.ok(participantService.getParticipant(id));
    }

    /**
     * Deletes a participant by identifier.
     *
     * @param id participant identifier
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteParticipant(@PathVariable String id) {
        participantService.deleteParticipant(id);
        return ResponseEntity.noContent().build();
    }
}
