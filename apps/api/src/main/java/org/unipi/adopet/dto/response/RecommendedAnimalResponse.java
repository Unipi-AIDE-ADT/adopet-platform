package org.unipi.adopet.dto.response;

import java.util.List;

public record RecommendedAnimalResponse(AnimalSummaryResponse animal, long score, List<String> reasons) {
}
