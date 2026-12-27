package org.unipi.adopet.service.impl;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.unipi.adopet.dto.response.MatchBreakdownResponse;
import org.unipi.adopet.dto.response.MatchBreakdownResponse.Part;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.model.embedded.CareRequirements;
import org.unipi.adopet.model.embedded.Household;
import org.unipi.adopet.model.embedded.Housing;
import org.unipi.adopet.model.embedded.Preferences;
import org.unipi.adopet.model.enums.ExperienceLevel;
import org.unipi.adopet.model.enums.HousingType;
import org.unipi.adopet.model.enums.Size;
import org.unipi.adopet.model.enums.Trait;

/** Pure Java, no database: how well an animal fits an adopter's home. */
@Component
public class MatchScoreCalculator {

    /** No requirements recorded = nothing ruled out. */
    private static final CareRequirements NO_REQUIREMENTS =
            CareRequirements.builder().okWithChildren(true).okWithOtherPets(true).build();

    /** A profile can be scored once home, household and experience are filled in. */
    public static boolean isComplete(AdopterProfile home) {
        return home != null && home.getHousing() != null && home.getHousehold() != null && home.getExperience() != null;
    }

    /** Empty when the profile is incomplete. Otherwise a breakdown, possibly "excluded". */
    public Optional<MatchBreakdownResponse> score(AdopterProfile home, Animal animal) {
        if (!isComplete(home)) {
            return Optional.empty();
        }
        CareRequirements need = animal.getRequirements() == null ? NO_REQUIREMENTS : animal.getRequirements();
        Housing housing = home.getHousing();
        Household household = home.getHousehold();

        if (need.isNeedsGarden() && !housing.isHasGarden()) {
            return Optional.of(MatchBreakdownResponse.excluded("Needs a home with a garden"));
        }
        if (!need.isOkWithChildren() && household.isHasChildren()) {
            return Optional.of(MatchBreakdownResponse.excluded("Not suited to a home with children"));
        }
        if (!need.isOkWithOtherPets() && household.getOtherPets() != null && !household.getOtherPets().isEmpty()) {
            return Optional.of(MatchBreakdownResponse.excluded("Needs to be the only pet"));
        }

        List<Part> parts = new ArrayList<>();

        boolean apartmentOk = animal.getSize() == Size.SMALL || animal.getTraits().contains(Trait.APARTMENT_FRIENDLY);
        parts.add(new Part("Home", housing.getType() == HousingType.HOUSE || apartmentOk ? 25 : 10, 25));

        int maxAlone = need.getMaxHoursAlone() == null ? 24 : need.getMaxHoursAlone();
        int extraHours = Math.max(0, home.getHoursAwayDaily() - maxAlone);
        parts.add(new Part("Hours alone", Math.max(0, 25 - 8 * extraHours), 25));

        parts.add(new Part("Children and pets", 15, 15));

        ExperienceLevel needed = need.getMinExperience() == null ? ExperienceLevel.BEGINNER : need.getMinExperience();
        int gap = needed.ordinal() - home.getExperience().ordinal();
        parts.add(new Part("Experience", gap <= 0 ? 20 : gap == 1 ? 8 : 0, 20));

        parts.add(new Part("Preferences", preferencePoints(home.getPreferences(), animal), 15));

        int total = parts.stream().mapToInt(Part::points).sum();
        return Optional.of(new MatchBreakdownResponse(total, false, null, parts));
    }

    private int preferencePoints(Preferences p, Animal a) {
        if (p == null) {
            return 15;
        }
        int points = 0;
        if (p.getSpecies().isEmpty() || p.getSpecies().contains(a.getSpecies())) {
            points += 5;
        }
        if (p.getSizes().isEmpty() || p.getSizes().contains(a.getSize())) {
            points += 5;
        }
        if (a.getBirthDate() == null) {
            points += 5;
        } else {
            long months = ChronoUnit.MONTHS.between(a.getBirthDate(), LocalDate.now());
            boolean aboveMin = p.getMinAgeMonths() == null || months >= p.getMinAgeMonths();
            boolean belowMax = p.getMaxAgeMonths() == null || months <= p.getMaxAgeMonths();
            if (aboveMin && belowMax) {
                points += 5;
            }
        }
        return points;
    }
}
