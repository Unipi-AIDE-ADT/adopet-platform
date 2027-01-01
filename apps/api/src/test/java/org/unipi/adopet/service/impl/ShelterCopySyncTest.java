package org.unipi.adopet.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.unipi.adopet.TestAnimals.animal;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.unipi.adopet.dto.request.ShelterRequest;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.Application;
import org.unipi.adopet.model.Shelter;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.Address;
import org.unipi.adopet.model.embedded.AdopterSnapshot;
import org.unipi.adopet.model.embedded.AnimalSnapshot;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.ApplicationStatus;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.service.ShelterService;

@SpringBootTest
class ShelterCopySyncTest {

    private static final String SHELTER = "TEST-S2";

    @Autowired
    ShelterService shelterService;
    @Autowired
    MongoTemplate mongo;

    @AfterEach
    void cleanUp() {
        Query ofShelter = Query.query(Criteria.where("shelter._id").is(SHELTER));
        mongo.remove(ofShelter, Animal.class);
        mongo.remove(ofShelter, User.class);
        mongo.remove(ofShelter, Application.class);
        mongo.remove(Query.query(Criteria.where("_id").is(SHELTER)), Shelter.class);
    }

    @Test
    void renamingAShelterUpdatesEveryCopy() {
        Shelter shelter = Shelter.builder().id(SHELTER).name("Old name")
                .address(Address.builder().city("Pisa").country("Italy").build())
                .location(new GeoJsonPoint(10.40, 43.72)).capacity(10).speciesAccepted(Set.of(Species.DOG)).build();
        mongo.insert(shelter);
        Animal animal = animal("TEST-SYNC", Species.DOG, AnimalStatus.AVAILABLE, Set.of(), LocalDate.of(2022, 1, 1));
        animal.setShelter(ShelterSummary.withLocation(shelter));
        mongo.insert(animal);
        mongo.insert(User.builder().email("sync.staff@example.org").passwordHash("not-a-real-hash").name("Sync Staff").role(Role.STAFF)
                .shelter(ShelterSummary.of(shelter)).createdAt(Instant.now()).build());
        mongo.insert(Application.builder().status(ApplicationStatus.PENDING).createdAt(Instant.now())
                .shelter(ShelterSummary.of(shelter)).animal(AnimalSnapshot.of(animal))
                .adopter(AdopterSnapshot.builder().id(new ObjectId().toHexString()).name("Sync Adopter").build()).build());

        shelterService.update(SHELTER, new ShelterRequest("New name",
                new ShelterRequest.AddressInput(null, "Lucca", null, null, "Italy"), 43.84, 10.50, null, 10,
                Set.of(Species.DOG)));

        Query ofShelter = Query.query(Criteria.where("shelter._id").is(SHELTER));
        Animal synced = mongo.findOne(ofShelter, Animal.class);
        assertThat(synced.getShelter().getName()).isEqualTo("New name");
        assertThat(synced.getShelter().getCity()).isEqualTo("Lucca");
        assertThat(synced.getShelter().getLocation().getX()).isEqualTo(10.50);
        assertThat(synced.getVersion()).isEqualTo(animal.getVersion() + 1);
        assertThat(mongo.findOne(ofShelter, User.class).getShelter().getName()).isEqualTo("New name");
        assertThat(mongo.findOne(ofShelter, Application.class).getShelter().getCity()).isEqualTo("Lucca");
    }
}
