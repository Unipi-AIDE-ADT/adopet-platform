package org.unipi.adopet.repository.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.unipi.adopet.model.Shelter;

public interface ShelterRepository extends MongoRepository<Shelter, String> {
}
