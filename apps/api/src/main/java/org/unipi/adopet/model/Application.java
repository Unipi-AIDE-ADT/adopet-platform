package org.unipi.adopet.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.unipi.adopet.model.embedded.AdopterSnapshot;
import org.unipi.adopet.model.embedded.AnimalSnapshot;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.embedded.StatusChange;
import org.unipi.adopet.model.enums.ApplicationStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("applications")
public class Application {

    @Id
    private String id;
    private ApplicationStatus status;
    private Instant createdAt;
    private Instant decidedAt;
    private String message;
    private String staffNote;
    private ShelterSummary shelter;
    private AdopterSnapshot adopter;
    private AnimalSnapshot animal;
    @Builder.Default
    private List<StatusChange> history = new ArrayList<>();
}
