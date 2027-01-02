package org.unipi.adopet.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The admin gives the new staff member a temporary password. */
public record CreateStaffRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(min = 8, max = 72) String temporaryPassword,
        @NotBlank String shelterId) {
}
