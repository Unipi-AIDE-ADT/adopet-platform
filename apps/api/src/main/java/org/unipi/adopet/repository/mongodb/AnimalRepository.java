package org.unipi.adopet.repository.mongodb;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.enums.AnimalStatus;

public interface AnimalRepository extends MongoRepository<Animal, String>, AnimalRepositoryCustom {

    Page<Animal> findByShelterId(String shelterId, Pageable pageable);

    /** Loads only the fields MatchScoreCalculator needs. */
    @Query(value = "{ 'status': { '$in': ?0 } }",
            fields = "{ 'species': 1, 'size': 1, 'birthDate': 1, 'traits': 1, 'requirements': 1 }")
    List<Animal> findForScoring(Collection<AnimalStatus> statuses);

    /** Moves an animal from one status to another. Returns 0 if it was no longer in the first one. */
    @Query("{ '_id': ?0, 'status': ?1 }")
    @Update("{ '$set': { 'status': ?2, 'updatedAt': ?3 }, '$inc': { 'version': 1 } }")
    long changeStatus(String animalId, AnimalStatus from, AnimalStatus to, Instant now);
    @Query("{ '_id': ?0 }")
    @Update("{ '$push': { 'photos': ?1 }, '$set': { 'updatedAt': ?2 }, '$inc': { 'version': 1 } }")
    void addPhoto(String animalId, String key, Instant now);

    @Query("{ '_id': ?0 }")
    @Update("{ '$pull': { 'photos': ?1 }, '$set': { 'updatedAt': ?2 }, '$inc': { 'version': 1 } }")
    void removePhoto(String animalId, String key, Instant now);

    /** Adoptable -> ADOPTED, and closes the open stay. Returns 0 if the animal is not adoptable or has no open stay. */
    @Query("{ '_id': ?0, 'status': { '$in': ?1 }, 'stays': { '$elemMatch': { 'outcomeDate': null } } }")
    @Update("{ '$set': { 'status': 'ADOPTED', 'updatedAt': ?2, "
            + "'stays.$.outcomeDate': ?2, 'stays.$.outcomeType': 'Adoption' }, '$inc': { 'version': 1 } }")
    long adopt(String animalId, Collection<AnimalStatus> adoptable, Instant now);

    /** Available animals without a photo or a description, oldest update first. */
    @Query(value = """
            { 'shelter._id': ?0, 'status': 'AVAILABLE', '$or': [
                { 'photos.0': { '$exists': false } }, { 'description': { '$in': [null, ''] } } ] }
            """,
            fields = "{ 'medical': 0, 'stays': 0, 'attributes': 0 }", sort = "{ 'updatedAt': 1 }")
    List<Animal> findIncomplete(String shelterId, Limit limit);

}
