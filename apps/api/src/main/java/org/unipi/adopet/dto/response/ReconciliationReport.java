package org.unipi.adopet.dto.response;

import java.time.Instant;
import java.util.List;

/**
 * Differences between MongoDB (the truth) and Neo4j. Lists show at most 100 ids each; the counts are complete.
 * clean = no differences and no failed outbox entries.
 */
public record ReconciliationReport(
        Instant checkedAt,
        Section animals,
        List<String> animalStatusMismatches,
        Section adopters,
        Section favorites,
        List<String> staleShelterCopies,
        long pendingOutbox,
        long failedOutbox,
        boolean clean) {

    public record Section(long inMongo, long inGraph, long missingCount, long extraCount,
                          List<String> missingInGraph, List<String> extraInGraph) {
    }
}
