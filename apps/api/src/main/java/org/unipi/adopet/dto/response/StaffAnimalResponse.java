package org.unipi.adopet.dto.response;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.unipi.adopet.model.embedded.CareRequirements;
import org.unipi.adopet.model.embedded.MedicalRecord;
import org.unipi.adopet.model.embedded.Stay;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Sex;
import org.unipi.adopet.model.enums.Size;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.model.enums.Trait;

/** The full record of an animal, for the staff of its shelter only. */
public record StaffAnimalResponse(
        String id, String name, Species species, String breed, String color, Sex sex, Size size,
        LocalDate birthDate, AnimalStatus status, Set<Trait> traits, String description, String shelterName,
        CareRequirements requirements, boolean vaccinated, boolean neutered,
        List<MedicalRecord> medicalRecords, List<Stay> stays, List<Photo> photos, Long version) {

    /** key names the photo when deleting it; url shows it. */
    public record Photo(String key, String url) {
    }
}
