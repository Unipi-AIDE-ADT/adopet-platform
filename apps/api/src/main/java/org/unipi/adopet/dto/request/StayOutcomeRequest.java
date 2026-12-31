package org.unipi.adopet.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Closes the open stay. "Adoption" is not allowed here: approving an application sets it. */
public record StayOutcomeRequest(
        @NotBlank @Size(max = 50) String outcomeType,
        @Size(max = 50) String outcomeSubtype) {
}
