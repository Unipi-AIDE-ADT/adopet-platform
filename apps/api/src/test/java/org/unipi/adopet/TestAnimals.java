package org.unipi.adopet;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.embedded.CareRequirements;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Sex;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.model.enums.Trait;

/** Valid test animals. All use the breed "Test Breed", so a breed filter isolates them from real data. */
public final class TestAnimals {

    public static final String BREED = "Test Breed";

    private TestAnimals() {
    }

    public static Animal animal(String id, Species species, AnimalStatus status, Set<Trait> traits, LocalDate birthDate) {
        return animal(id, species, status, traits, birthDate, 10.40, 43.72);      // Pisa
    }

    public static Animal animal(String id, Species species, AnimalStatus status, Set<Trait> traits,
                                LocalDate birthDate, double lng, double lat) {
        return Animal.builder()
                .id(id)
                .name("Test " + id)
                .species(species)
                .breed(BREED)
                .sex(Sex.FEMALE)
                .birthDate(birthDate)
                .status(status)
                .traits(traits)
                .shelter(ShelterSummary.builder().id("TEST-S1").name("Test shelter").city("Pisa")
                        .location(new GeoJsonPoint(lng, lat)).build())
                .requirements(CareRequirements.builder().okWithChildren(true).okWithOtherPets(true).build())
                .updatedAt(Instant.now())
                .build();
    }
}
