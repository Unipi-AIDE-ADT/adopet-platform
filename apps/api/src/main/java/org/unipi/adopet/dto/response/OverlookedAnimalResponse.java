package org.unipi.adopet.dto.response;

/** daysInShelter counts from the open stay's intake; null when there is no open stay. */
public record OverlookedAnimalResponse(AnimalSummaryResponse animal, long favorites, Long daysInShelter) {
}
