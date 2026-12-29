package org.unipi.adopet.repository.mongodb;

import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.model.enums.Role;

@RequiredArgsConstructor
public class UserRepositoryCustomImpl implements UserRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public void replaceProfile(String adopterId, AdopterProfile profile) {
        mongo.updateFirst(
                Query.query(Criteria.where("_id").is(adopterId).and("role").is(Role.ADOPTER)),
                new Update().set("adopterProfile", profile),
                User.class);
    }
}
