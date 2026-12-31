package org.unipi.adopet.mapper;

import java.time.Instant;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.unipi.adopet.dto.response.ApplicationResponse;
import org.unipi.adopet.dto.response.ApplicationReviewResponse;
import org.unipi.adopet.dto.response.FitCheckResponse;
import org.unipi.adopet.dto.response.ReviewQueueItemResponse;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.Application;
import org.unipi.adopet.model.embedded.AnimalSnapshot;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.repository.storage.PhotoStorage;

@Component
@RequiredArgsConstructor
public class ApplicationMapper {

    private final PhotoStorage photoStorage;
    private final AnimalMapper animalMapper;
    private final UserMapper userMapper;

    public ApplicationResponse toResponse(Application application) {
        ShelterSummary shelter = application.getShelter();
        return new ApplicationResponse(
                application.getId(), application.getStatus(), application.getCreatedAt(), application.getDecidedAt(),
                application.getMessage(), application.getStaffNote(),
                animalRef(application.getAnimal()),
                new ApplicationResponse.ShelterRef(shelter.getId(), shelter.getName(), shelter.getCity()),
                application.getHistory());
    }

    public ReviewQueueItemResponse toQueueItem(Application application, Instant overdueBefore, boolean beingReviewed) {
        return new ReviewQueueItemResponse(
                application.getId(), animalRef(application.getAnimal()), application.getAdopter().getName(),
                application.getCreatedAt(), application.getCreatedAt().isBefore(overdueBefore), beingReviewed);
    }

    public ApplicationReviewResponse toReview(Application application, Animal animal, List<FitCheckResponse> checks) {
        return new ApplicationReviewResponse(
                toResponse(application),
                application.getAdopter().getName(),
                userMapper.toProfileInput(application.getAdopter().getProfile()),
                animal == null ? null : animalMapper.toSummary(animal),
                animal == null ? null : animal.getRequirements(),
                checks);
    }

    private ApplicationResponse.AnimalRef animalRef(AnimalSnapshot animal) {
        return new ApplicationResponse.AnimalRef(animal.getId(), animal.getName(), animal.getSpecies(), animal.getBreed(),
                animal.getPhoto() == null ? null : photoStorage.url(animal.getPhoto()));
    }
}
