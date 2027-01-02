package org.unipi.adopet.repository.mongodb;

import java.util.Collection;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.unipi.adopet.dto.request.AdopterFilter;
import org.unipi.adopet.dto.request.TeamFilter;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.enums.Role;

/** Queries and updates of users that need MongoTemplate. */
public interface UserRepositoryCustom {

    /** Accounts of the given roles that match the filter. */
    Page<User> searchTeam(Collection<Role> roles, TeamFilter filter, Pageable pageable);

    Page<User> searchAdopters(AdopterFilter filter, Pageable pageable);

    /** Sets the role and the shelter (null removes it). Empty if there is no account with one of these roles. */
    Optional<User> changeRole(String userId, Collection<Role> currentRoles, Role role, @Nullable ShelterSummary shelter);
}
