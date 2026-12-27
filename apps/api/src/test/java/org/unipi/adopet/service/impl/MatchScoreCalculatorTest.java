package org.unipi.adopet.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.unipi.adopet.dto.response.MatchBreakdownResponse;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.model.embedded.CareRequirements;
import org.unipi.adopet.model.embedded.Household;
import org.unipi.adopet.model.embedded.Housing;
import org.unipi.adopet.model.enums.ExperienceLevel;
import org.unipi.adopet.model.enums.HousingType;
import org.unipi.adopet.model.enums.Size;
import org.unipi.adopet.model.enums.Species;

class MatchScoreCalculatorTest {

    private final MatchScoreCalculator calculator = new MatchScoreCalculator();

    @Test
    void perfectFitScoresHundred() {
        MatchBreakdownResponse result = calculator.score(home(HousingType.HOUSE, true, false, ExperienceLevel.EXPERT, 4),
                animal(false, true)).orElseThrow();

        assertThat(result.excluded()).isFalse();
        assertThat(result.score()).isEqualTo(100);
    }

    @Test
    void partialFitLosesPointsPerPart() {
        // apartment + medium animal: 10; 8 h away vs 6 allowed: 25 - 16 = 9; one level short: 8
        MatchBreakdownResponse result = calculator.score(home(HousingType.APARTMENT, false, false, ExperienceLevel.BEGINNER, 8),
                animal(false, true)).orElseThrow();

        assertThat(result.score()).isEqualTo(10 + 9 + 15 + 8 + 15);
    }

    @Test
    void hardRulesExcludeTheAnimal() {
        assertThat(calculator.score(home(HousingType.HOUSE, false, false, ExperienceLevel.EXPERT, 4), animal(true, true))
                .orElseThrow().excluded()).isTrue();
        assertThat(calculator.score(home(HousingType.HOUSE, true, true, ExperienceLevel.EXPERT, 4), animal(false, false))
                .orElseThrow().excluded()).isTrue();
    }

    @Test
    void incompleteProfileHasNoScore() {
        assertThat(calculator.score(new AdopterProfile(), animal(false, true))).isEmpty();
    }

    private static AdopterProfile home(HousingType type, boolean garden, boolean children,
                                       ExperienceLevel experience, int hoursAway) {
        return AdopterProfile.builder()
                .housing(Housing.builder().type(type).areaSqm(80).hasGarden(garden).build())
                .household(Household.builder().hasChildren(children).otherPets(List.of()).build())
                .experience(experience)
                .hoursAwayDaily(hoursAway)
                .build();
    }

    private static Animal animal(boolean needsGarden, boolean okWithChildren) {
        return Animal.builder()
                .id("A1")
                .species(Species.DOG)
                .size(Size.MEDIUM)
                .traits(Set.of())
                .requirements(CareRequirements.builder()
                        .minExperience(ExperienceLevel.INTERMEDIATE)
                        .maxHoursAlone(6)
                        .okWithChildren(okWithChildren)
                        .okWithOtherPets(true)
                        .needsGarden(needsGarden)
                        .build())
                .build();
    }
}
