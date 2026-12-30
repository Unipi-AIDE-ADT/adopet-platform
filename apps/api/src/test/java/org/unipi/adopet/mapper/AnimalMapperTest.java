package org.unipi.adopet.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.unipi.adopet.TestAnimals;
import org.unipi.adopet.dto.response.StaffAnimalResponse;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.embedded.Stay;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.repository.storage.PhotoStorage;

class AnimalMapperTest {

    private final PhotoStorage photoStorage = mock(PhotoStorage.class);
    private final AnimalMapper mapper = new AnimalMapper(photoStorage);

    /** The edit form sends these values back, so a missing one would be erased. */
    @Test
    void staffSeeTheFullRecord() {
        LocalDate birthDate = LocalDate.of(2023, 4, 1);
        Stay stay = Stay.builder().intakeDate(Instant.now()).intakeType("Stray").foundLocation("Via Roma").build();
        Animal animal = TestAnimals.animal("TEST-A1", Species.DOG, AnimalStatus.AVAILABLE, Set.of(), birthDate);
        animal.setStays(List.of(stay));
        animal.setPhotos(List.of("animals/1.jpg"));
        animal.setVersion(4L);
        when(photoStorage.url("animals/1.jpg")).thenReturn("http://photos/animals/1.jpg");

        StaffAnimalResponse response = mapper.toStaff(animal);

        assertThat(response.birthDate()).isEqualTo(birthDate);
        assertThat(response.stays()).containsExactly(stay);
        assertThat(response.photos())
                .containsExactly(new StaffAnimalResponse.Photo("animals/1.jpg", "http://photos/animals/1.jpg"));
        assertThat(response.version()).isEqualTo(4L);
    }
}
