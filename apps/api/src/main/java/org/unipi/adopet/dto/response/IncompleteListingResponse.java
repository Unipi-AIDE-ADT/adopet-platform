package org.unipi.adopet.dto.response;

/** An available animal whose listing is not finished, and what it lacks. */
public record IncompleteListingResponse(AnimalSummaryResponse animal, boolean photoMissing, boolean descriptionMissing) {
}
