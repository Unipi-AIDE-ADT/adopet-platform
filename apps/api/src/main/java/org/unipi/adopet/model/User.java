package org.unipi.adopet.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.enums.Role;

/** One class for every role. The role-specific parts are null where they do not apply. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("users")
public class User {

    @Id
    private String id;                                    // stored as ObjectId
    private String email;
    @ToString.Exclude
    private String passwordHash;
    private String name;
    private Role role;
    private Instant createdAt;
    private ShelterSummary shelter;                       // STAFF only
    @Builder.Default
    private List<String> favorites = new ArrayList<>();   // ADOPTER only
    private AdopterProfile adopterProfile;                // ADOPTER only
}
