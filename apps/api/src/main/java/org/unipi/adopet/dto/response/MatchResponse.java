package org.unipi.adopet.dto.response;

/** An animal card with the adopter's match %. score is null when it cannot be computed. */
public record MatchResponse(AnimalSummaryResponse animal, Integer score) {
}
