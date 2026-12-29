package org.unipi.adopet.dto.response;

import java.time.Instant;
import java.util.List;

import org.unipi.adopet.model.embedded.StatusChange;
import org.unipi.adopet.model.enums.ApplicationStatus;
import org.unipi.adopet.model.enums.Species;

/** An application as the adopter sees it. Everything comes from the application document itself. */
public record ApplicationResponse(
        String id, ApplicationStatus status, Instant createdAt, Instant decidedAt,
        String message, String staffNote,
        AnimalRef animal, ShelterRef shelter, List<StatusChange> history) {

    public record AnimalRef(String id, String name, Species species, String breed, String photoUrl) {
    }

    public record ShelterRef(String id, String name, String city) {
    }
}
