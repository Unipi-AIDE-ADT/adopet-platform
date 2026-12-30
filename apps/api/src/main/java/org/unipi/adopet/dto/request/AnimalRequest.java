package org.unipi.adopet.dto.request;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.unipi.adopet.model.enums.ExperienceLevel;
import org.unipi.adopet.model.enums.Sex;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.model.enums.Trait;

/**
 * The staff animal form. The intake fields are used on create only; version is required on edit.
 */
public record AnimalRequest(
        @Size(max = 100) String name,
        @NotNull Species species,
        @NotBlank String breed,
        @Size(max = 50) String color,
        @NotNull Sex sex,
        @PastOrPresent LocalDate birthDate,
        org.unipi.adopet.model.enums.Size size,
        Set<Trait> traits,
        @Valid RequirementsInput requirements,
        @Size(max = 5000) String description,
        boolean vaccinated,
        boolean neutered,
        @Size(max = 50) String intakeType,
        @Size(max = 50) String intakeCondition,
        @Size(max = 200) String foundLocation,
        Long version) {

    public record RequirementsInput(
            ExperienceLevel minExperience,
            @Min(0) @Max(24) Integer maxHoursAlone,
            boolean okWithChildren,
            boolean okWithOtherPets,
            boolean needsGarden) {
    }
}
