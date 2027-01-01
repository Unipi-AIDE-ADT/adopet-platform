package org.unipi.adopet.repository.mongodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.unipi.adopet.TestAnimals.animal;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.unipi.adopet.dto.response.ApprovalRateResponse;
import org.unipi.adopet.dto.response.LengthOfStayResponse;
import org.unipi.adopet.dto.response.MonthlyAdoptionsResponse;
import org.unipi.adopet.dto.response.OutcomeCountResponse;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.Application;
import org.unipi.adopet.model.embedded.AdopterSnapshot;
import org.unipi.adopet.model.embedded.AnimalSnapshot;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.embedded.Stay;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.ApplicationStatus;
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

    @Test
    void lengthOfStayAveragesFinishedStays() {
        List<LengthOfStayResponse> rows = analyticsRepository.lengthOfStay(SHELTER);

        // DOG: 10 days (Feb 28 -> Mar 10) and 32 days (Mar 1 -> Apr 2) = 21.0
        // CAT: 13 days (Mar 20 -> Apr 2) and 10 days (Jan 1 -> Jan 11) = 11.5; the open stay is ignored
        assertThat(rows).extracting(LengthOfStayResponse::species, LengthOfStayResponse::averageDays, LengthOfStayResponse::stays)
                .containsExactly(tuple(Species.DOG, 21.0, 2L), tuple(Species.CAT, 11.5, 2L));
    }

    @Test
    void outcomesCountEachType() {
        assertThat(analyticsRepository.outcomes(SHELTER)).containsExactly(
                new OutcomeCountResponse("Adoption", 3), new OutcomeCountResponse("Transfer", 1));
    }

    @Test
    void approvalRateCountsDecidedApplicationsOnly() {
        mongo.insert(List.of(
                        decided(ApplicationStatus.APPROVED, 24), decided(ApplicationStatus.REJECTED, 48),
                        decided(ApplicationStatus.REJECTED, 72), decided(ApplicationStatus.WITHDRAWN, 1)),
                Application.class);
        try {
            assertThat(analyticsRepository.approvalRates(SHELTER)).containsExactly(
                    new ApprovalRateResponse(SHELTER, "Test shelter", 3, 1, 0.333, 48.0));
        } finally {
            mongo.remove(Query.query(Criteria.where("shelter._id").is(SHELTER)), Application.class);
        }
    }

    static Application decided(ApplicationStatus status, int hours) {
        return Application.builder()
                .status(status)
                .createdAt(MARCH)
                .decidedAt(MARCH.plusSeconds(hours * 3600L))
                .shelter(ShelterSummary.builder().id(SHELTER).name("Test shelter").city("Pisa").build())
                .adopter(AdopterSnapshot.builder().id(new ObjectId().toHexString()).name("Test adopter").build())
                .animal(AnimalSnapshot.builder().id("TEST-AN1").species(Species.DOG).breed("Test Breed").build())
                .build();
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
