package org.unipi.adopet.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.unipi.adopet.TestAnimals.animal;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.Application;
import org.unipi.adopet.model.GraphOutboxEntry;
import org.unipi.adopet.model.embedded.AdopterSnapshot;
import org.unipi.adopet.model.embedded.AnimalSnapshot;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.embedded.Stay;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.ApplicationStatus;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.service.ReviewService;
import org.unipi.adopet.service.exception.BusinessException;

@SpringBootTest
class ApprovalRaceTest {

    private static final String ANIMAL_ID = "TEST-RACE";

    @Autowired
    private ReviewService reviewService;
    @Autowired
    private MongoTemplate mongo;
    @Autowired
    private Neo4jClient neo4j;

    private final List<String> adopterIds = new ArrayList<>();

    @AfterEach
    void cleanUp() {
        mongo.remove(Query.query(Criteria.where("_id").is(ANIMAL_ID)), Animal.class);
        mongo.remove(Query.query(Criteria.where("animal._id").is(ANIMAL_ID)), Application.class);
        mongo.remove(Query.query(Criteria.where("payload.animalId").is(ANIMAL_ID)), GraphOutboxEntry.class);
        neo4j.query("MATCH (n) WHERE n.id = $animalId OR n.id IN $adopterIds DETACH DELETE n")
                .bind(ANIMAL_ID).to("animalId").bind(adopterIds).to("adopterIds").run();
    }

    @Test
    void onlyOneOfTwoSimultaneousApprovalsWins() throws Exception {
        Animal animal = animal(ANIMAL_ID, Species.DOG, AnimalStatus.RESERVED, Set.of(), LocalDate.now().minusYears(1));
        animal.setStays(new ArrayList<>(List.of(Stay.builder().intakeDate(Instant.now()).build())));
        mongo.insert(animal);
        String first = insertApplication(animal);
        String second = insertApplication(animal);

        AuthenticatedUser staffA = staff();
        AuthenticatedUser staffB = staff();
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Future<Boolean> a = pool.submit(approve(staffA, first, start));
        Future<Boolean> b = pool.submit(approve(staffB, second, start));
        start.countDown();
        int wins = (a.get() ? 1 : 0) + (b.get() ? 1 : 0);
        pool.shutdown();

        assertThat(wins).isEqualTo(1);
        Animal after = mongo.findById(ANIMAL_ID, Animal.class);
        assertThat(after.getStatus()).isEqualTo(AnimalStatus.ADOPTED);
        assertThat(after.getStays()).hasSize(1);
        assertThat(after.getStays().get(0).getOutcomeType()).isEqualTo("Adoption");
        List<Application> apps = mongo.find(Query.query(Criteria.where("animal._id").is(ANIMAL_ID)), Application.class);
        assertThat(apps).extracting(Application::getStatus)
                .containsExactlyInAnyOrder(ApplicationStatus.APPROVED, ApplicationStatus.REJECTED);
    }

    /** Like a reviewer: a write conflict means "try again"; a business error means "someone else won". */
    private Callable<Boolean> approve(AuthenticatedUser staff, String applicationId, CountDownLatch start) {
        return () -> {
            start.await();
            for (int attempt = 1; attempt <= 3; attempt++) {
                try {
                    reviewService.approve(staff, applicationId, "Welcome!");
                    return true;
                } catch (BusinessException e) {
                    return false;
                } catch (RuntimeException e) {
                    Thread.sleep(50L * attempt);
                }
            }
            return false;
        };
    }

    private String insertApplication(Animal animal) {
        String adopterId = new ObjectId().toHexString();
        adopterIds.add(adopterId);
        return mongo.insert(Application.builder()
                .status(ApplicationStatus.PENDING)
                .createdAt(Instant.now())
                .shelter(ShelterSummary.of(animal.getShelter()))
                .adopter(AdopterSnapshot.builder().id(adopterId).name("Racer " + adopterIds.size()).build())
                .animal(AnimalSnapshot.of(animal))
                .build()).getId();
    }

    private static AuthenticatedUser staff() {
        return new AuthenticatedUser(new ObjectId().toHexString(), "staff@example.org", "Staff", Role.STAFF,
                "TEST-S1", "Test shelter");
    }
}
