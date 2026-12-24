package org.unipi.adopet.repository.neo4j;

import java.util.Collection;
import java.util.List;

import org.unipi.adopet.dto.response.RecommendationResponse;
import org.unipi.adopet.dto.response.TasteResponse;

public interface AnimalNodeRepositoryCustom {

    List<RecommendationResponse> alsoLiked(String adopterId, int limit);

    List<RecommendationResponse> similar(String animalId, int limit);

    List<RecommendationResponse> forYou(String adopterId, int limit);

    List<TasteResponse> adoptersLikeYouAdopted(String adopterId, int limit);

    List<RecommendationResponse> overlooked(Collection<String> animalIds, int limit);
}
