package org.unipi.adopet.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A new intake. */
public record StayRequest(
        @NotBlank @Size(max = 50) String intakeType,
        @Size(max = 50) String intakeCondition,
        @Size(max = 200) String foundLocation) {
}
