package org.unipi.adopet.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.unipi.adopet.dto.response.AnimalSummaryResponse;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.repository.storage.PhotoStorage;
import org.unipi.adopet.util.DateUtils;

@Component
@RequiredArgsConstructor
public class AnimalMapper {

    private final PhotoStorage photoStorage;

    public AnimalSummaryResponse toSummary(Animal animal) {
        return toSummary(animal, null);
    }

    public AnimalSummaryResponse toSummary(Animal animal, Double distanceKm) {
        ShelterSummary shelter = animal.getShelter();
        return new AnimalSummaryResponse(
                animal.getId(), animal.getName(), animal.getSpecies(), animal.getBreed(),
                animal.getSex(), animal.getSize(), DateUtils.ageMonths(animal.getBirthDate()),
                animal.getStatus(), animal.getTraits(),
                shelter == null ? null : shelter.getId(),
                shelter == null ? null : shelter.getName(),
                shelter == null ? null : shelter.getCity(),
                firstPhotoUrl(animal), distanceKm);
    }

    private String firstPhotoUrl(Animal animal) {
        if (animal.getPhotos() == null || animal.getPhotos().isEmpty()) {
            return null;
        }
        return photoStorage.url(animal.getPhotos().get(0));
    }
}
