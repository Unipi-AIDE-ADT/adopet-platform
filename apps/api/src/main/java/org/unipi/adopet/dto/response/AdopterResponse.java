package org.unipi.adopet.dto.response;

import java.time.Instant;

/** A row of the Adopters tab. city is null until the home profile is completed. */
public record AdopterResponse(String id, String email, String name,
                              String city, boolean profileComplete, Instant createdAt) {
}
