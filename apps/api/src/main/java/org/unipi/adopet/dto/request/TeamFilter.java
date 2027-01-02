package org.unipi.adopet.dto.request;

import org.unipi.adopet.model.enums.Role;

/** Filters of the Admins tab; all optional. q searches in name and email. */
public record TeamFilter(String q, Role role, String shelterId) {
}
