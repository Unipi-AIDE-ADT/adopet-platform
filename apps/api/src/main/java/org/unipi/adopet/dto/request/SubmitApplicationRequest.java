package org.unipi.adopet.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmitApplicationRequest(@NotBlank String animalId, @Size(max = 4000) String message) {
}
