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
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.dto.request.StaffAnimalFilter;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.model.enums.Trait;

@SpringBootTest
@Transactional
class AnimalSearchTest {

    @Autowired
    private AnimalRepository animalRepository;

    @BeforeEach
    void insertAnimals() {
        LocalDate twoYearsAgo = LocalDate.now().minusMonths(24);
        animalRepository.insert(List.of(
                animal("TEST-A1", Species.DOG, AnimalStatus.AVAILABLE, Set.of(Trait.PLAYFUL), twoYearsAgo),
                animal("TEST-A2", Species.CAT, AnimalStatus.AVAILABLE, Set.of(Trait.PLAYFUL), twoYearsAgo),
                animal("TEST-A3", Species.DOG, AnimalStatus.ADOPTED, Set.of(Trait.PLAYFUL), twoYearsAgo),
                animal("TEST-A4", Species.DOG, AnimalStatus.RESERVED, Set.of(Trait.CALM), LocalDate.now().minusMonths(3))));
    }

    @Test
    void showsAdoptableAnimalsOfTheSpecies() {
        assertThat(ids(new AnimalSearchRequest(Species.DOG, BREED, null, null, null, null, null, null, null)))
                .containsExactlyInAnyOrder("TEST-A1", "TEST-A4");
    }

    @Test
    void combinesTraitAndAgeFilters() {
        assertThat(ids(new AnimalSearchRequest(Species.DOG, BREED, null, Set.of(Trait.PLAYFUL), 12, null, null, null, null)))
                .containsExactly("TEST-A1");
        assertThat(ids(new AnimalSearchRequest(null, BREED, null, null, null, 6, null, null, null)))
                .containsExactly("TEST-A4");
    }

    @Test
    void staffSearchTheirShelterByNameBreedOrId() {
        assertThat(staffIds(new StaffAnimalFilter(null, null, null)))
                .containsExactlyInAnyOrder("TEST-A1", "TEST-A2", "TEST-A3", "TEST-A4");
        assertThat(staffIds(new StaffAnimalFilter("st-a2", null, null))).containsExactly("TEST-A2");
        assertThat(staffIds(new StaffAnimalFilter(" test breed ", Species.DOG, AnimalStatus.ADOPTED)))
                .containsExactly("TEST-A3");
        assertThat(staffIds(new StaffAnimalFilter("TEST.A1", null, null))).isEmpty();      // a dot is only a dot
    }

    private List<String> staffIds(StaffAnimalFilter filter) {
        return animalRepository.findInShelter("TEST-S1", filter, PageRequest.of(0, 50)).map(Animal::getId).getContent();
    }

    private List<String> ids(AnimalSearchRequest filters) {
        return animalRepository.search(filters, PageRequest.of(0, 50)).map(Animal::getId).getContent();
    }
}
