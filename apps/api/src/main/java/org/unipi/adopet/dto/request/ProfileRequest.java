package org.unipi.adopet.dto.request;

import java.util.List;
import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.unipi.adopet.model.enums.ExperienceLevel;
import org.unipi.adopet.model.enums.HousingType;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.model.enums.Trait;

/** The adopter's home profile, as the web app sends and receives it. */
public record ProfileRequest(
        @Size(max = 100) String city,
        @NotNull @Valid HousingInput housing,
        @NotNull @Valid HouseholdInput household,
        @NotNull ExperienceLevel experience,
        @Min(0) @Max(24) int hoursAwayDaily,
        @Valid PreferencesInput preferences) {

    public record HousingInput(@NotNull HousingType type, @Min(0) int areaSqm, boolean hasGarden, boolean isRented) {
    }

    public record HouseholdInput(boolean hasChildren, List<@Size(max = 50) String> otherPets) {
    }

    public record PreferencesInput(
            Set<Species> species, Set<org.unipi.adopet.model.enums.Size> sizes,
            @Min(0) Integer minAgeMonths, @Min(0) Integer maxAgeMonths, Set<Trait> traits) {
    }
}
