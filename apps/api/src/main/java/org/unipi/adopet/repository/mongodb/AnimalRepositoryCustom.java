package org.unipi.adopet.repository.mongodb;

import org.bson.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.GeoResult;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.dto.request.StaffAnimalFilter;
import org.unipi.adopet.model.Animal;
import org.jspecify.annotations.Nullable;
import java.time.Instant;
import java.util.Optional;
import java.util.List;

import org.unipi.adopet.model.embedded.MedicalRecord;
import org.unipi.adopet.model.embedded.Stay;
import java.util.Map;

import org.unipi.adopet.model.Shelter;



public interface AnimalRepositoryCustom {

    /** AnimalService caches these first pages of a search in Redis; later pages always come from MongoDB. */
    int CACHED_PAGES = 3;

    Page<Animal> search(AnimalSearchRequest filters, Pageable pageable);
    Page<GeoResult<Animal>> searchNear(AnimalSearchRequest filters, Pageable pageable);
    /** One shelter's animals that match the filters. */
    Page<Animal> findInShelter(String shelterId, StaffAnimalFilter filter, Pageable pageable);

    void addMedicalRecord(String animalId, MedicalRecord record, Instant now);

    /** Closes the open stay and the animal. False if there is no open stay. */
    boolean closeStay(String animalId, String outcomeType, @Nullable String outcomeSubtype, Instant now);

    /** Starts a new stay; the animal is AVAILABLE again. False if a stay is still open. */
    boolean openStay(String animalId, Stay stay, Instant now);

    /** The dashboard's numbers, computed in one aggregation. Empty when the shelter has no animals. */
    Optional<Document> dashboardFigures(String shelterId, Instant monthStart);

    /** Only the ids of a shelter's AVAILABLE animals. */
    List<String> findAvailableIds(String shelterId);
    /** Shelter id -> number of animals that live there now. */
    Map<String, Long> countInShelters();

    /** Writes the shelter's new name, city and location into the copy inside each of its animals. */
    void updateShelterCopies(Shelter shelter);

    List<String> findIdsByShelter(String shelterId);

    /** Animal id -> status, for every animal. */
    Map<String, String> findAllStatuses();

    /** Every pair of shelter id ("id") and shelter name ("name") that occurs in the animals. */
    List<Document> findShelterCopies();

}
