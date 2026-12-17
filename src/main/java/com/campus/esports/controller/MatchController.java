package com.campus.esports.controller;

import com.campus.esports.dto.MatchResponse;
import com.campus.esports.dto.RecordMatchResultRequest;
import com.campus.esports.model.MatchStatus;
import com.campus.esports.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Thin REST controller for viewing matches and recording polymorphic match results.
 */
@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;

    /**
     * Constructs the match controller.
     *
     * @param matchService match application service
     */
    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    /**
     * Lists matches optionally filtered by tournament ID and/or match status.
     *
     * @param tournamentId optional tournament identifier
     * @param status       optional status filter
     * @return list of match DTOs
     */
    @GetMapping
    public ResponseEntity<List<MatchResponse>> listMatches(
            @RequestParam(required = false) String tournamentId,
            @RequestParam(required = false) MatchStatus status) {
        return ResponseEntity.ok(matchService.listMatches(tournamentId, status));
    }

    /**
     * Retrieves a single match by identifier.
     *
     * @param id match identifier
     * @return match DTO
     */
    @GetMapping("/{id}")
    public ResponseEntity<MatchResponse> getMatch(@PathVariable String id) {
        return ResponseEntity.ok(matchService.getMatch(id));
    }

    /**
     * Records a result onto a match and updates tournament progression and standings.
     *
     * @param id      match identifier
     * @param request result payload
     * @return updated match DTO
     */
    @PostMapping("/{id}/result")
    public ResponseEntity<MatchResponse> recordResult(
            @PathVariable String id,
            @Valid @RequestBody RecordMatchResultRequest request) {
        return ResponseEntity.ok(matchService.recordResult(id, request));
    }
}
