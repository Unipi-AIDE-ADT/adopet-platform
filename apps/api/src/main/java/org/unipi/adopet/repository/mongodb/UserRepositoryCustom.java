package org.unipi.adopet.repository.mongodb;

import org.unipi.adopet.model.embedded.AdopterProfile;

/** Queries and updates of users that need MongoTemplate. */
public interface UserRepositoryCustom {

    /** Replaces only the profile, and only for an adopter. */
    void replaceProfile(String adopterId, AdopterProfile profile);
}
