package org.unipi.adopet.service;

import java.util.List;

import org.unipi.adopet.dto.response.RecommendedAnimalResponse;
import org.unipi.adopet.dto.response.TasteResponse;

public interface RecommendationService {

    List<RecommendedAnimalResponse> forYou(String userId);

    List<RecommendedAnimalResponse> alsoLiked(String userId);

    List<TasteResponse> adoptersLikeYou(String userId);
}
