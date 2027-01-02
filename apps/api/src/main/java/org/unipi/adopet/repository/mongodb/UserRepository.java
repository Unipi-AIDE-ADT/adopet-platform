package org.unipi.adopet.repository.mongodb;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.AdopterProfile;
import java.util.List;


public interface UserRepository extends MongoRepository<User, String>, UserRepositoryCustom {


    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    /** Saves an animal, unless it is already saved or the user has 100. Returns 1 if it was added, otherwise 0. */
    @Query("{ '_id': ?0, 'favorites': { '$ne': ?1 }, 'favorites.99': { '$exists': false } }")
    @Update("{ '$push': { 'favorites': ?1 } }")
    long addFavorite(String userId, String animalId);

    /** Returns 1 if the animal was removed, 0 if it was not saved. */
    @Query("{ '_id': ?0, 'favorites': ?1 }")
    @Update("{ '$pull': { 'favorites': ?1 } }")
    long removeFavorite(String userId, String animalId);
    /** Replaces only the profile, and only for an adopter. */
    @Query("{ '_id': ?0, 'role': 'ADOPTER' }")
    @Update("{ '$set': { 'adopterProfile': ?1 } }")
    void replaceProfile(String adopterId, AdopterProfile profile);
    /** Every staff account that has a shelter, with only the fields the shelter list shows. */
    @Query(value = "{ 'role': 'STAFF', 'shelter._id': { '$ne': null } }",
            fields = "{ 'name': 1, 'email': 1, 'shelter': 1 }")
    List<User> findShelterStaff();

    /** Writes the shelter's new name and city into the copy inside each of its staff accounts. */
    @Query("{ 'shelter._id': ?0, 'role': 'STAFF' }")
    @Update("{ '$set': { 'shelter.name': ?1, 'shelter.city': ?2 } }")
    void updateShelterCopies(String shelterId, String name, String city);

    /** Every adopter, with only the id and the saved animals. */
    @Query(value = "{ 'role': 'ADOPTER' }", fields = "{ 'favorites': 1 }")
    List<User> findAdoptersWithFavorites();

}
