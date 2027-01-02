package org.unipi.adopet.dto.response;

import java.time.Instant;

import org.unipi.adopet.model.enums.Role;

/** A row of the Admins tab. shelterId and shelterName only for staff. */
public record UserResponse(String id, String email, String name, Role role,
                           String shelterId, String shelterName, Instant createdAt) {
}
