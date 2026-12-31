package org.unipi.adopet.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.unipi.adopet.dto.response.FitCheckResponse;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.model.embedded.CareRequirements;
import org.unipi.adopet.model.embedded.Household;
import org.unipi.adopet.model.embedded.Housing;
import org.unipi.adopet.model.enums.ExperienceLevel;
import org.unipi.adopet.model.enums.HousingType;
import org.unipi.adopet.model.enums.Size;
import org.unipi.adopet.model.enums.Trait;

/** Compares an adopter's home with an animal's care requirements, for the review page. */
@Component
public class FitCheckCalculator {

    /** One line per requirement; empty when the profile or the animal is missing. */
    public List<FitCheckResponse> check(AdopterProfile home, Animal animal) {
        if (animal == null || !MatchScoreCalculator.isComplete(home)) {
            return List.of();
        }
        CareRequirements need = animal.getRequirements() == null
                ? CareRequirements.builder().okWithChildren(true).okWithOtherPets(true).build()
                : animal.getRequirements();
        Housing housing = home.getHousing();
        Household household = home.getHousehold();
        List<String> otherPets = household.getOtherPets() == null ? List.of() : household.getOtherPets();
        List<FitCheckResponse> checks = new ArrayList<>();

        checks.add(new FitCheckResponse("Garden",
                !need.isNeedsGarden() || housing.isHasGarden(),
                (housing.isHasGarden() ? "Has a garden" : "No garden") + (need.isNeedsGarden() ? " (needs one)" : "")));

        boolean homeOk = housing.getType() == HousingType.HOUSE
                || animal.getSize() == Size.SMALL || animal.getTraits().contains(Trait.APARTMENT_FRIENDLY);
        checks.add(new FitCheckResponse("Home", homeOk,
                housing.getType() + ", " + housing.getAreaSqm() + " m²" + (housing.isRented() ? ", rented" : "")));

        checks.add(new FitCheckResponse("Children",
                need.isOkWithChildren() || !household.isHasChildren(),
                household.isHasChildren() ? "Children at home" : "No children"));

        checks.add(new FitCheckResponse("Other pets",
                need.isOkWithOtherPets() || otherPets.isEmpty(),
                otherPets.isEmpty() ? "No other pets" : String.join(", ", otherPets)));

        Integer maxAlone = need.getMaxHoursAlone();
        checks.add(new FitCheckResponse("Hours alone",
                maxAlone == null || home.getHoursAwayDaily() <= maxAlone,
                "Away " + home.getHoursAwayDaily() + " h a day; can be alone " + (maxAlone == null ? "any time" : maxAlone + " h")));

        ExperienceLevel needed = need.getMinExperience() == null ? ExperienceLevel.BEGINNER : need.getMinExperience();
        checks.add(new FitCheckResponse("Experience",
                home.getExperience().ordinal() >= needed.ordinal(),
                home.getExperience() + " (needs " + needed + ")"));
        return checks;
    }
}
