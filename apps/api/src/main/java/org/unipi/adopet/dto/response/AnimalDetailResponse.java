package org.unipi.adopet.dto.response;

import java.util.List;
import java.util.Set;

import org.unipi.adopet.model.embedded.CareRequirements;
import org.unipi.adopet.model.embedded.MedicalRecord;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Sex;
import org.unipi.adopet.model.enums.Size;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.model.enums.Trait;

/** The animal page. match is null for guests and for adopters without a complete profile. */
public record AnimalDetailResponse(
        String id, String name, Species species, String breed, String color, Sex sex, Size size,
        Integer ageMonths, AnimalStatus status, Set<Trait> traits, String description,
        String shelterId, String shelterName, String shelterCity,
        CareRequirements requirements, boolean vaccinated, boolean neutered, List<MedicalRecord> medicalRecords,
        List<String> photoUrls, Long version,
        List<AnimalSummaryResponse> similar,
        MatchBreakdownResponse match) {

    public AnimalDetailResponse withMatch(MatchBreakdownResponse newMatch) {
        return new AnimalDetailResponse(id, name, species, breed, color, sex, size, ageMonths, status, traits,
                description, shelterId, shelterName, shelterCity, requirements, vaccinated, neutered,
                medicalRecords, photoUrls, version, similar, newMatch);
    }
}
