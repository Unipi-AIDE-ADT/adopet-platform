package org.unipi.adopet.dto.request;

import java.util.Set;

import org.unipi.adopet.model.enums.Size;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.model.enums.Trait;

/** Query parameters of GET /api/v1/animals. Every filter is optional. */
public record AnimalSearchRequest(
        Species species, String breed, Size animalSize, Set<Trait> traits,
        Integer minAgeMonths, Integer maxAgeMonths,
        Double lat, Double lng, Double distanceKm) {

    public boolean hasDistance() {
        return lat != null && lng != null && distanceKm != null;
    }
}
