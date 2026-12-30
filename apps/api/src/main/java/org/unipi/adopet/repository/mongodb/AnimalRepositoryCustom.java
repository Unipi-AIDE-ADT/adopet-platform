package org.unipi.adopet.repository.mongodb;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.GeoResult;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.model.Animal;
import org.jspecify.annotations.Nullable;
import org.unipi.adopet.model.enums.AnimalStatus;


public interface AnimalRepositoryCustom {

    /** AnimalService caches these first pages of a search in Redis; later pages always come from MongoDB. */
    int CACHED_PAGES = 3;

    Page<Animal> search(AnimalSearchRequest filters, Pageable pageable);
    Page<GeoResult<Animal>> searchNear(AnimalSearchRequest filters, Pageable pageable);
    /** One shelter's animals, in one status or in all of them. */
    Page<Animal> findInShelter(String shelterId, @Nullable AnimalStatus status, Pageable pageable);


}
