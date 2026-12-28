package org.unipi.adopet.service;

import java.util.List;

import org.unipi.adopet.dto.response.CompareResponse;
import org.unipi.adopet.dto.response.MatchResponse;

public interface FavoriteService {

    /** Saved animals, most recently saved first, with the match %. */
    List<MatchResponse> list(String userId);

    void save(String userId, String animalId);

    void unsave(String userId, String animalId);

    /** Two or three of the user's saved animals, side by side. */
    List<CompareResponse> compare(String userId, List<String> animalIds);
}
