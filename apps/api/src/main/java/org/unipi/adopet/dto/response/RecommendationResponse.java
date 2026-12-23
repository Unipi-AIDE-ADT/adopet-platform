package org.unipi.adopet.dto.response;

import java.util.List;

public record RecommendationResponse(String animalId, long score, List<String> reasons) {
}
