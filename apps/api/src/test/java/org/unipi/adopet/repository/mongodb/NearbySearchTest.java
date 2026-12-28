package org.unipi.adopet.repository.mongodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.unipi.adopet.TestAnimals.BREED;
import static org.unipi.adopet.TestAnimals.animal;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.geo.GeoResult;
import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Species;

@SpringBootTest
@Transactional
class NearbySearchTest {

    private static final double PISA_LAT = 43.72;
    private static final double PISA_LNG = 10.40;

    @Autowired
    private AnimalRepository animalRepository;

    @BeforeEach
    void insertAnimals() {
        LocalDate born = LocalDate.now().minusYears(2);
        animalRepository.insert(List.of(
                animal("TEST-PISA", Species.DOG, AnimalStatus.AVAILABLE, Set.of(), born, PISA_LNG, PISA_LAT),
                animal("TEST-FLORENCE", Species.DOG, AnimalStatus.AVAILABLE, Set.of(), born, 11.25, 43.77)));
    }

    @Test
    void findsOnlyAnimalsInsideTheRadius() {
        Page<GeoResult<Animal>> page = near(10);

        assertThat(page.getContent()).extracting(r -> r.getContent().getId()).containsExactly("TEST-PISA");
        assertThat(page.getContent().get(0).getDistance().getValue()).isLessThan(1.0);
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    void sortsByDistanceAndReportsKilometres() {
        Page<GeoResult<Animal>> page = near(100);

        assertThat(page.getContent()).extracting(r -> r.getContent().getId()).containsExactly("TEST-PISA", "TEST-FLORENCE");
        assertThat(page.getContent().get(1).getDistance().getValue()).isBetween(60.0, 80.0);   // Pisa-Florence is about 70 km
        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    private Page<GeoResult<Animal>> near(double km) {
        return animalRepository.searchNear(
                new AnimalSearchRequest(null, BREED, null, null, null, null, PISA_LAT, PISA_LNG, km),
                PageRequest.of(0, 20));
    }
}
