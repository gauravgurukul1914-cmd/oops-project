package com.campus.esports.model;

import java.util.Map;

/**
 * Contract for domain entities capable of exporting human-readable and structured summaries.
 */
public interface Exportable {

    /**
     * Generates a formatted plain-text summary of the entity state.
     *
     * @return formatted multi-line report string
     */
    String exportSummary();

    /**
     * Produces a structured key-value representation suitable for JSON export.
     *
     * @return immutable or defensively copied map of exportable fields
     */
    Map<String, Object> exportStructuredData();
}
