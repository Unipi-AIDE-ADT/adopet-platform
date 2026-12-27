package org.unipi.adopet.repository.mongodb;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.unipi.adopet.model.Animal;

public interface AnimalRepository extends MongoRepository<Animal, String>, AnimalRepositoryCustom {

    Page<Animal> findByShelterId(String shelterId, Pageable pageable);
}
