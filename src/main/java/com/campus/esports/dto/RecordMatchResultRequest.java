package com.campus.esports.dto;

import java.util.Map;

/**
 * Polymorphic match result submission payload supporting head-to-head scores (Knockout/League)
 * as well as lobby placements and kill counts (Battle Royale).
 *
 * @param scoreA     score of participant A (Knockout/League)
 * @param scoreB     score of participant B (Knockout/League)
 * @param placements participantId to rank 1..N (Battle Royale)
 * @param kills      participantId to elimination count (Battle Royale)
 */
public record RecordMatchResultRequest(
        Integer scoreA,
        Integer scoreB,
        Map<String, Integer> placements,
        Map<String, Integer> kills) {
}
