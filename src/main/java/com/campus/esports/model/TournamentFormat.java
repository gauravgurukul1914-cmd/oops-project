package com.campus.esports.model;

/**
 * Supported competitive tournament formats.
 */
public enum TournamentFormat {
    /** Single-elimination bracket where losing knocks a participant out. */
    KNOCKOUT,
    /** Round-robin league format with points for wins, draws, and losses. */
    LEAGUE,
    /** Multi-participant survival lobby scored by placement and eliminations. */
    BATTLE_ROYALE
}
