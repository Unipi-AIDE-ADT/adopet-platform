package org.unipi.adopet.dto.response;

import java.util.Set;

import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Sex;
import org.unipi.adopet.model.enums.Size;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.model.enums.Trait;

/** An animal card. distanceKm is set only by distance searches. */
public record AnimalSummaryResponse(
        String id, String name, Species species, String breed, Sex sex, Size size, Integer ageMonths,
        AnimalStatus status, Set<Trait> traits,
        String shelterId, String shelterName, String shelterCity,
        String photoUrl, Double distanceKm) {
}
