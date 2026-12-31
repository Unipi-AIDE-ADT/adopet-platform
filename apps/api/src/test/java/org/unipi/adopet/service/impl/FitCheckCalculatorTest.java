package org.unipi.adopet.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.unipi.adopet.dto.response.FitCheckResponse;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.model.embedded.CareRequirements;
import org.unipi.adopet.model.embedded.Household;
import org.unipi.adopet.model.embedded.Housing;
import org.unipi.adopet.model.enums.ExperienceLevel;
import org.unipi.adopet.model.enums.HousingType;
import org.unipi.adopet.model.enums.Size;

class FitCheckCalculatorTest {

    private final FitCheckCalculator calculator = new FitCheckCalculator();

    @Test
    void flagsEachUnmetRequirement() {
        AdopterProfile home = AdopterProfile.builder()
                .housing(Housing.builder().type(HousingType.APARTMENT).areaSqm(60).hasGarden(false).isRented(true).build())
                .household(Household.builder().hasChildren(true).otherPets(List.of("cat")).build())
                .experience(ExperienceLevel.BEGINNER)
                .hoursAwayDaily(9)
                .build();
        Animal animal = Animal.builder()
                .size(Size.LARGE)
                .traits(Set.of())
                .requirements(CareRequirements.builder()
                        .needsGarden(true).okWithChildren(false).okWithOtherPets(false)
                        .maxHoursAlone(4).minExperience(ExperienceLevel.EXPERT).build())
                .build();

        List<FitCheckResponse> checks = calculator.check(home, animal);

        assertThat(checks).extracting(FitCheckResponse::label)
                .containsExactly("Garden", "Home", "Children", "Other pets", "Hours alone", "Experience");
        assertThat(checks).allMatch(check -> !check.ok());
        assertThat(checks.get(1).detail()).contains("rented");
    }

    @Test
    void noProfileMeansNoChecks() {
        assertThat(calculator.check(null, Animal.builder().build())).isEmpty();
    }
}
