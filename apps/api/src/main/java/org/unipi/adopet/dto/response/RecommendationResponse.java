package org.unipi.adopet.dto.response;

import java.util.List;

/** One row of a graph recommendation: which animal, how strong, and why. */
public record RecommendationResponse(String animalId, long score, List<String> reasons) {
}
