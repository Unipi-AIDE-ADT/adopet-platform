package org.unipi.adopet.dto.request;

import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.unipi.adopet.model.enums.Species;

public record ShelterRequest(
        @NotBlank @Size(max = 200) String name,
        @NotNull @Valid AddressInput address,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude,
        @Valid ContactInput contact,
        @PositiveOrZero int capacity,
        @NotEmpty Set<Species> speciesAccepted) {

    public record AddressInput(
            @Size(max = 200) String street,
            @NotBlank @Size(max = 100) String city,
            @Size(max = 100) String province,
            @Size(max = 20) String zipCode,
            @NotBlank @Size(max = 100) String country) {
    }

    public record ContactInput(@Email String email, @Size(max = 30) String phone, @Size(max = 200) String website) {
    }
}
