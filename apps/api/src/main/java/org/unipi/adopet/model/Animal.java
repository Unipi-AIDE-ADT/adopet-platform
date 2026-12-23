package org.unipi.adopet.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;
import org.unipi.adopet.model.embedded.CareRequirements;
import org.unipi.adopet.model.embedded.Medical;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.embedded.Stay;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Sex;
import org.unipi.adopet.model.enums.Size;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.model.enums.Trait;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("animals")
public class Animal {

    @MongoId(FieldType.STRING)
    private String id;
    private String name;
    private Species species;
    private String breed;
    private String color;
    private Sex sex;
    private LocalDate birthDate;
    private Size size;
    private AnimalStatus status;
    private ShelterSummary shelter;
    @Builder.Default
    private Set<Trait> traits = new HashSet<>();
    private CareRequirements requirements;
    @Builder.Default
    private Map<String, Object> attributes = new HashMap<>();
    private Medical medical;
    @Builder.Default
    private List<Stay> stays = new ArrayList<>();
    @Builder.Default
    private List<String> photos = new ArrayList<>();
    private String description;
    private Instant updatedAt;
    @Version
    private Long version;
}
