package org.unipi.adopet.repository.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.unipi.adopet.model.Application;
import org.unipi.adopet.model.enums.ApplicationStatus;

public interface ApplicationRepository extends MongoRepository<Application, String> {

    long countByShelterIdAndStatus(String shelterId, ApplicationStatus status);
    boolean existsByAnimalIdAndStatus(String animalId, ApplicationStatus status);


}
