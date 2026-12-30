package org.unipi.adopet.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.unipi.adopet.dto.response.AnimalSummaryResponse;
import org.unipi.adopet.dto.response.CompareResponse;
import org.unipi.adopet.dto.response.MatchBreakdownResponse;
import org.unipi.adopet.dto.response.StaffAnimalResponse;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.repository.storage.PhotoStorage;
import org.unipi.adopet.util.DateUtils;
import java.util.List;
import org.unipi.adopet.dto.response.AnimalDetailResponse;
import org.unipi.adopet.model.embedded.Medical;
import java.util.HashSet;
import org.unipi.adopet.dto.request.AnimalRequest;
import org.unipi.adopet.model.embedded.CareRequirements;
import org.unipi.adopet.model.embedded.Medical;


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
    public AnimalDetailResponse toDetail(Animal animal, List<AnimalSummaryResponse> similar) {
        ShelterSummary shelter = animal.getShelter();
        Medical medical = animal.getMedical() == null ? new Medical() : animal.getMedical();
        List<String> photoUrls = animal.getPhotos() == null ? List.of()
                : animal.getPhotos().stream().map(photoStorage::url).toList();
        return new AnimalDetailResponse(
                animal.getId(), animal.getName(), animal.getSpecies(), animal.getBreed(), animal.getColor(),
                animal.getSex(), animal.getSize(), DateUtils.ageMonths(animal.getBirthDate()),
                animal.getStatus(), animal.getTraits(), animal.getDescription(),
                shelter == null ? null : shelter.getId(),
                shelter == null ? null : shelter.getName(),
                shelter == null ? null : shelter.getCity(),
                animal.getRequirements(), medical.isVaccinated(), medical.isNeutered(),
                medical.getRecords() == null ? List.of() : medical.getRecords(),
                photoUrls, animal.getVersion(), similar, null);
    }



    private String firstPhotoUrl(Animal animal) {
        if (animal.getPhotos() == null || animal.getPhotos().isEmpty()) {
            return null;
        }
        return photoStorage.url(animal.getPhotos().get(0));
    }

    public CompareResponse toCompare(Animal animal, MatchBreakdownResponse match) {
        Medical medical = animal.getMedical() == null ? new Medical() : animal.getMedical();
        return new CompareResponse(toSummary(animal), animal.getRequirements(),
                medical.isVaccinated(), medical.isNeutered(), match);
    }
    /** Copies the form into the animal. Leaves id, shelter, status, stays, photos and medical records alone. */
    public void copyInto(AnimalRequest r, Animal animal) {
        animal.setName(r.name());
        animal.setSpecies(r.species());
        animal.setBreed(r.breed());
        animal.setColor(r.color());
        animal.setSex(r.sex());
        animal.setBirthDate(r.birthDate());
        animal.setSize(r.size());
        animal.setTraits(r.traits() == null ? new HashSet<>() : new HashSet<>(r.traits()));
        animal.setDescription(r.description());
        AnimalRequest.RequirementsInput q = r.requirements();
        animal.setRequirements(q == null ? null : CareRequirements.builder()
                .minExperience(q.minExperience())
                .maxHoursAlone(q.maxHoursAlone())
                .okWithChildren(q.okWithChildren())
                .okWithOtherPets(q.okWithOtherPets())
                .needsGarden(q.needsGarden())
                .build());
        Medical medical = animal.getMedical() == null ? Medical.builder().build() : animal.getMedical();
        medical.setVaccinated(r.vaccinated());
        medical.setNeutered(r.neutered());
        animal.setMedical(medical);
    }

    public StaffAnimalResponse toStaff(Animal animal) {
        ShelterSummary shelter = animal.getShelter();
        Medical medical = animal.getMedical() == null ? Medical.builder().build() : animal.getMedical();
        List<StaffAnimalResponse.Photo> photos = animal.getPhotos() == null ? List.of()
                : animal.getPhotos().stream()
                        .map(key -> new StaffAnimalResponse.Photo(key, photoStorage.url(key)))
                        .toList();
        return new StaffAnimalResponse(
                animal.getId(), animal.getName(), animal.getSpecies(), animal.getBreed(), animal.getColor(),
                animal.getSex(), animal.getSize(), animal.getBirthDate(), animal.getStatus(),
                animal.getTraits(), animal.getDescription(), shelter == null ? null : shelter.getName(),
                animal.getRequirements(), medical.isVaccinated(), medical.isNeutered(),
                medical.getRecords() == null ? List.of() : medical.getRecords(),
                animal.getStays() == null ? List.of() : animal.getStays(),
                photos, animal.getVersion());
    }
}
