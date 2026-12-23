package org.unipi.adopet.repository.mongodb;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.model.enums.Sex;
import org.unipi.adopet.model.enums.Species;

@SpringBootTest
@Transactional
class MongoRepositoriesTest {

    @Autowired
    private AnimalRepository animalRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    void savesAndFindsAnimalByEmbeddedShelterId() {
        animalRepository.insert(Animal.builder()
                .id("TEST-A1")
                .name("Test")
                .species(Species.DOG)
                .breed("Labrador Retriever Mix")
                .sex(Sex.FEMALE)
                .status(AnimalStatus.AVAILABLE)
                .shelter(ShelterSummary.builder().id("TEST-S1").name("Test shelter").city("Pisa")
                        .location(new GeoJsonPoint(10.40, 43.72)).build())
                .updatedAt(Instant.now())
                .build());

        assertThat(animalRepository.findByShelterId("TEST-S1", Pageable.unpaged()).getContent())
                .extracting(Animal::getId)
                .containsExactly("TEST-A1");
    }

    @Test
    void generatesObjectIdAndFindsUserByEmail() {
        User saved = userRepository.insert(User.builder()
                .email("test.user@example.com")
                .passwordHash("x")
                .name("Test User")
                .role(Role.ADOPTER)
                .createdAt(Instant.now())
                .build());

        assertThat(saved.getId()).hasSize(24);
        assertThat(userRepository.findByEmail("test.user@example.com")).isPresent();
    }
}
