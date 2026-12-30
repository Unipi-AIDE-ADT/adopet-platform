package org.unipi.adopet.repository.mongodb;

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


}
