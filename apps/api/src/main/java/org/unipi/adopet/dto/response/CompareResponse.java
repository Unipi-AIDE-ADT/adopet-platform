package org.unipi.adopet.dto.response;

import org.unipi.adopet.model.embedded.CareRequirements;

/** One column of the comparison table. */
public record CompareResponse(
        AnimalSummaryResponse animal, CareRequirements requirements,
        boolean vaccinated, boolean neutered, MatchBreakdownResponse match) {
}
