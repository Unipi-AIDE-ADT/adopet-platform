package org.unipi.adopet.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.security.AuthenticatedUser;

/** Who is signed in. shelterId and shelterName are set for staff only. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MeResponse(String id, String email, String name, Role role, String shelterId, String shelterName) {

    public static MeResponse of(User user) {
        return new MeResponse(user.getId(), user.getEmail(), user.getName(), user.getRole(),
                user.getShelter() == null ? null : user.getShelter().getId(),
                user.getShelter() == null ? null : user.getShelter().getName());
    }

    public static MeResponse of(AuthenticatedUser user) {
        return new MeResponse(user.id(), user.email(), user.name(), user.role(), user.shelterId(), user.shelterName());
    }
}
