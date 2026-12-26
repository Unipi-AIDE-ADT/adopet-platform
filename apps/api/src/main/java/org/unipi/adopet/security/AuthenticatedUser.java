package org.unipi.adopet.security;

import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.enums.Role;

/** The signed-in user, as stored in the access token. */
public record AuthenticatedUser(
        String id, String email, String name, Role role,
        String shelterId, String shelterName) {

    public static AuthenticatedUser of(User user) {
        ShelterSummary shelter = user.getShelter();
        return new AuthenticatedUser(user.getId(), user.getEmail(), user.getName(), user.getRole(),
                shelter == null ? null : shelter.getId(),
                shelter == null ? null : shelter.getName());
    }
}
