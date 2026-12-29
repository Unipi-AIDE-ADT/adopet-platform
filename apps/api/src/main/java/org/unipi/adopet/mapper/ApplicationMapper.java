package org.unipi.adopet.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.unipi.adopet.dto.response.ApplicationResponse;
import org.unipi.adopet.model.Application;
import org.unipi.adopet.model.embedded.AnimalSnapshot;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.repository.storage.PhotoStorage;

@Component
@RequiredArgsConstructor
public class ApplicationMapper {

    private final PhotoStorage photoStorage;

    public ApplicationResponse toResponse(Application application) {
        AnimalSnapshot animal = application.getAnimal();
        ShelterSummary shelter = application.getShelter();
        return new ApplicationResponse(
                application.getId(), application.getStatus(), application.getCreatedAt(), application.getDecidedAt(),
                application.getMessage(), application.getStaffNote(),
                new ApplicationResponse.AnimalRef(animal.getId(), animal.getName(), animal.getSpecies(), animal.getBreed(),
                        animal.getPhoto() == null ? null : photoStorage.url(animal.getPhoto())),
                new ApplicationResponse.ShelterRef(shelter.getId(), shelter.getName(), shelter.getCity()),
                application.getHistory());
    }
}
