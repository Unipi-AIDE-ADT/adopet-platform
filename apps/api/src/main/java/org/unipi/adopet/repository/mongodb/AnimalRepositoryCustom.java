package org.unipi.adopet.repository.mongodb;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.GeoResult;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.dto.request.StaffAnimalFilter;
import org.unipi.adopet.model.Animal;
import org.jspecify.annotations.Nullable;
import org.unipi.adopet.model.enums.AnimalStatus;
import java.time.Instant;

import org.unipi.adopet.model.embedded.MedicalRecord;
import org.unipi.adopet.model.embedded.Stay;



public interface AnimalRepositoryCustom {

    /** AnimalService caches these first pages of a search in Redis; later pages always come from MongoDB. */
    int CACHED_PAGES = 3;

    Page<Animal> search(AnimalSearchRequest filters, Pageable pageable);
    Page<GeoResult<Animal>> searchNear(AnimalSearchRequest filters, Pageable pageable);
    /** One shelter's animals, in one status or in all of them. */
    Page<Animal> findInShelter(String shelterId, @Nullable AnimalStatus status, Pageable pageable);
    void addMedicalRecord(String animalId, MedicalRecord record, Instant now);

    /** Closes the open stay and the animal. False if there is no open stay. */
    boolean closeStay(String animalId, String outcomeType, @Nullable String outcomeSubtype, Instant now);

    /** Starts a new stay; the animal is AVAILABLE again. False if a stay is still open. */
    boolean openStay(String animalId, Stay stay, Instant now);



}
