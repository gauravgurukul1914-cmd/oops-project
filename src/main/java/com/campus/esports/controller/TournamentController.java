package com.campus.esports.controller;

import com.campus.esports.dto.CreateTournamentRequest;
import com.campus.esports.dto.EnrollParticipantRequest;
import com.campus.esports.dto.LeaderboardEntryResponse;
import com.campus.esports.dto.MatchResponse;
import com.campus.esports.dto.TournamentDetailResponse;
import com.campus.esports.dto.TournamentExportResponse;
import com.campus.esports.dto.TournamentResponse;
import com.campus.esports.dto.UpdateTournamentStatusRequest;
import com.campus.esports.model.TournamentFormat;
import com.campus.esports.model.TournamentStatus;
import com.campus.esports.service.TournamentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Thin REST controller exposing tournament management, enrollment, bracket generation,
 * standings, and export endpoints.
 */
@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {

    private final TournamentService tournamentService;

    /**
     * Constructs the tournament controller.
     *
     * @param tournamentService tournament application service
     */
    public TournamentController(TournamentService tournamentService) {
        this.tournamentService = tournamentService;
    }

    /**
     * Lists tournaments optionally filtered by status and/or format.
     *
     * @param status optional status filter
     * @param format optional format filter
     * @return matching tournaments
     */
    @GetMapping
    public ResponseEntity<List<TournamentResponse>> listTournaments(
            @RequestParam(required = false) TournamentStatus status,
            @RequestParam(required = false) TournamentFormat format) {
        return ResponseEntity.ok(tournamentService.listTournaments(status, format));
    }

    /**
     * Creates a new tournament.
     *
     * @param request validated tournament creation request
     * @return created tournament summary
     */
    @PostMapping
    public ResponseEntity<TournamentResponse> createTournament(@Valid @RequestBody CreateTournamentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tournamentService.createTournament(request));
    }

    /**
     * Retrieves detailed tournament data including roster, matches, and live standings.
     *
     * @param id tournament identifier
     * @return detailed tournament DTO
     */
    @GetMapping("/{id}")
    public ResponseEntity<TournamentDetailResponse> getTournamentDetail(@PathVariable String id) {
        return ResponseEntity.ok(tournamentService.getTournamentDetail(id));
    }

    /**
     * Updates a tournament's lifecycle status (e.g., archiving).
     *
     * @param id      tournament identifier
     * @param request target status payload
     * @return updated tournament summary
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<TournamentResponse> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateTournamentStatusRequest request) {
        return ResponseEntity.ok(tournamentService.updateStatus(id, request.status()));
    }

    /**
     * Deletes a tournament and its associated matches.
     *
     * @param id tournament identifier
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTournament(@PathVariable String id) {
        tournamentService.deleteTournament(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Enrolls an existing participant into the specified tournament.
     *
     * @param id      tournament identifier
     * @param request enrollment payload
     * @return updated tournament summary
     */
    @PostMapping("/{id}/enroll")
    public ResponseEntity<TournamentResponse> enrollParticipant(
            @PathVariable String id,
            @Valid @RequestBody EnrollParticipantRequest request) {
        return ResponseEntity.ok(tournamentService.enrollParticipant(id, request.participantId()));
    }

    /**
     * Generates a polymorphic bracket or match schedule for the tournament.
     *
     * @param id tournament identifier
     * @return newly generated matches
     */
    @PostMapping("/{id}/schedule")
    public ResponseEntity<List<MatchResponse>> generateSchedule(@PathVariable String id) {
        return ResponseEntity.ok(tournamentService.generateSchedule(id));
    }

    /**
     * Computes live standings using the tournament's format {@code ScoringStrategy}.
     *
     * @param id tournament identifier
     * @return ranked leaderboard entries
     */
    @GetMapping("/{id}/standings")
    public ResponseEntity<List<LeaderboardEntryResponse>> getStandings(@PathVariable String id) {
        return ResponseEntity.ok(tournamentService.getStandings(id));
    }

    /**
     * Exports formatted tournament summary and structured data via {@code Exportable}.
     *
     * @param id tournament identifier
     * @return tournament export payload
     */
    @GetMapping("/{id}/export")
    public ResponseEntity<TournamentExportResponse> exportTournament(@PathVariable String id) {
        return ResponseEntity.ok(tournamentService.exportTournament(id));
    }
}
