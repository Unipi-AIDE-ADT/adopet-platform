package org.unipi.adopet.model.embedded;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.enums.Species;

/** The animal as applied for. Never updated. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnimalSnapshot {
    @Field("_id")
    private String id;
    private String name;
    private Species species;
    private String breed;
    private String photo;

    public static AnimalSnapshot of(Animal animal) {
        return AnimalSnapshot.builder()
                .id(animal.getId())
                .name(animal.getName())
                .species(animal.getSpecies())
                .breed(animal.getBreed())
                .photo(animal.getPhotos().isEmpty() ? null : animal.getPhotos().get(0))
                .build();
    }
}
