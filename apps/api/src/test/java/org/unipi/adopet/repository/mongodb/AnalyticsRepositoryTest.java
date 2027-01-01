package org.unipi.adopet.repository.mongodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.unipi.adopet.TestAnimals.animal;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.unipi.adopet.dto.response.MonthlyAdoptionsResponse;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.embedded.Stay;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Species;

@SpringBootTest
class AnalyticsRepositoryTest {

    static final String SHELTER = "TEST-S1";
    static final Instant MARCH = day(2025, 3, 10);
    static final Instant APRIL = day(2025, 4, 2);

    @Autowired
    AnalyticsRepository analyticsRepository;
    @Autowired
    MongoTemplate mongo;

    @BeforeEach
    void insertAnimals() {
        mongo.insert(List.of(
                        withStays("TEST-AN1", Species.DOG, AnimalStatus.ADOPTED, stay(day(2025, 2, 28), MARCH, "Adoption")),
                        withStays("TEST-AN2", Species.DOG, AnimalStatus.ADOPTED, stay(day(2025, 3, 1), APRIL, "Adoption")),
                        withStays("TEST-AN3", Species.CAT, AnimalStatus.ADOPTED, stay(day(2025, 3, 20), APRIL, "Adoption")),
                        withStays("TEST-AN4", Species.CAT, AnimalStatus.AVAILABLE,
                                stay(day(2025, 1, 1), day(2025, 1, 11), "Transfer"), stay(day(2025, 5, 1), null, null))),
                Animal.class);
    }

    @AfterEach
    void cleanUp() {
        mongo.remove(Query.query(Criteria.where("shelter._id").is(SHELTER)), Animal.class);
    }

    @Test
    void adoptionsPerMonthGroupsByMonthAndSpecies() {
        List<MonthlyAdoptionsResponse> rows = analyticsRepository.adoptionsPerMonth(SHELTER, day(2025, 1, 1));

        assertThat(rows).containsExactly(
                new MonthlyAdoptionsResponse("2025-03", Species.DOG, 1),
                new MonthlyAdoptionsResponse("2025-04", Species.CAT, 1),
                new MonthlyAdoptionsResponse("2025-04", Species.DOG, 1));
    }

    @Test
    void sinceCutsOlderAdoptions() {
        assertThat(analyticsRepository.adoptionsPerMonth(SHELTER, day(2025, 4, 1))).hasSize(2);
    }

    static Animal withStays(String id, Species species, AnimalStatus status, Stay... stays) {
        Animal animal = animal(id, species, status, Set.of(), LocalDate.of(2022, 1, 1));
        animal.setStays(new ArrayList<>(List.of(stays)));
        return animal;
    }

    static Stay stay(Instant intake, Instant outcome, String outcomeType) {
        return Stay.builder().intakeDate(intake).outcomeDate(outcome).outcomeType(outcomeType).build();
    }

    static Instant day(int year, int month, int day) {
        return LocalDate.of(year, month, day).atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
