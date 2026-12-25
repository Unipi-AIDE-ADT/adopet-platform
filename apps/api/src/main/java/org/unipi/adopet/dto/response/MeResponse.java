package org.unipi.adopet.dto.response;

import org.unipi.adopet.model.User;
import org.unipi.adopet.model.enums.Role;

/** Who is signed in. shelterId and shelterName are set for staff only. */
public record MeResponse(String id, String email, String name, Role role, String shelterId, String shelterName) {

    public static MeResponse of(User user) {
        return new MeResponse(user.getId(), user.getEmail(), user.getName(), user.getRole(),
                user.getShelter() == null ? null : user.getShelter().getId(),
                user.getShelter() == null ? null : user.getShelter().getName());
    }
}
