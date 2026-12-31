package org.unipi.adopet.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record MedicalRecordRequest(
        @NotBlank @Size(max = 50) String type,        // e.g. Vaccination, Checkup, Surgery
        @NotNull @PastOrPresent LocalDate date,
        @Size(max = 1000) String note) {
}
