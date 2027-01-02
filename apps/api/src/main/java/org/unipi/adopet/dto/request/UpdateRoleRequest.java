package org.unipi.adopet.dto.request;

import jakarta.validation.constraints.NotNull;
import org.unipi.adopet.model.enums.Role;

/** role is STAFF or ADMIN. shelterId is required for STAFF and ignored for ADMIN. */
public record UpdateRoleRequest(@NotNull Role role, String shelterId) {
}
