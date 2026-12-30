package org.unipi.adopet.dto.response;

import java.time.Instant;

/** A row of the review queue. beingReviewed: a colleague holds the review lock (task AL-88). */
public record ReviewQueueItemResponse(
        String id, ApplicationResponse.AnimalRef animal, String adopterName,
        Instant createdAt, boolean overdue, boolean beingReviewed) {
}
