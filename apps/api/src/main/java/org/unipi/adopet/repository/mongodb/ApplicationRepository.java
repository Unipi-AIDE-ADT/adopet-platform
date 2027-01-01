package org.unipi.adopet.repository.mongodb;

import org.jspecify.annotations.Nullable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.unipi.adopet.model.Application;
import org.unipi.adopet.model.enums.ApplicationStatus;

import java.time.Instant;
import java.util.List;

public interface ApplicationRepository extends MongoRepository<Application, String> {

    long countByShelterIdAndStatus(String shelterId, ApplicationStatus status);
    boolean existsByAnimalIdAndStatus(String animalId, ApplicationStatus status);

    /** All applications of an adopter, newest first, without the copied profile. */
    @Query(value = "{ 'adopter._id': ?0 }", fields = "{ 'adopter.profile': 0 }", sort = "{ 'createdAt': -1 }")
    List<Application> findByAdopter(String adopterId);

    /** PENDING -> WITHDRAWN. Returns 0 if this adopter has no pending application with this id. */
    @Query("{ '_id': ?0, 'adopter._id': ?1, 'status': 'PENDING' }")
    @Update("{ '$set': { 'status': 'WITHDRAWN', 'decidedAt': ?2 }, "
            + "'$push': { 'history': { 'status': 'WITHDRAWN', 'at': ?2, 'by': ?1 } } }")
    long withdraw(String applicationId, String adopterId, Instant now);

    /** The approved applications of an adopter, newest decision first. */
    @Query(value = "{ 'adopter._id': ?0, 'status': 'APPROVED' }",
            fields = "{ 'adopter.profile': 0 }", sort = "{ 'decidedAt': -1 }")
    List<Application> findAdoptions(String adopterId);

    /** The review queue of a shelter: pending applications, oldest first, without the copied profile. */
    @Query(value = "{ 'shelter._id': ?0, 'status': 'PENDING' }",
            fields = "{ 'adopter.profile': 0 }", sort = "{ 'createdAt': 1 }")
    List<Application> findPending(String shelterId);


    /** PENDING -> APPROVED or REJECTED. Returns 0 if this shelter has no pending application with this id. */
    @Query("{ '_id': ?0, 'shelter._id': ?1, 'status': 'PENDING' }")
    @Update("{ '$set': { 'status': ?2, 'decidedAt': ?5, 'staffNote': ?3 }, "
            + "'$push': { 'history': { 'status': ?2, 'at': ?5, 'by': ?4 } } }")
    long decide(String applicationId, String shelterId, ApplicationStatus decision,
                @Nullable String note, String staffId, Instant now);

    /** Rejects every application for the animal that is still pending. */
    @Query("{ 'animal._id': ?0, 'status': 'PENDING' }")
    @Update("{ '$set': { 'status': 'REJECTED', 'decidedAt': ?3, 'staffNote': ?1 }, "
            + "'$push': { 'history': { 'status': 'REJECTED', 'at': ?3, 'by': ?2 } } }")
    void rejectPending(String animalId, String note, String staffId, Instant now);
    /** Writes the shelter's new name and city into the copy inside each of its applications. */
    @Query("{ 'shelter._id': ?0 }")
    @Update("{ '$set': { 'shelter.name': ?1, 'shelter.city': ?2 } }")
    void updateShelterCopies(String shelterId, String name, String city);

}
