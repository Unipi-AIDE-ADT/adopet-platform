package org.unipi.adopet.model.embedded;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.mapping.Field;
import org.unipi.adopet.model.Shelter;

/**
 * Copy of a shelter inside animals (with location), staff users and applications (without).
 * Spring does not write null fields, so the stored copy without location is {_id, name, city}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShelterSummary {

    @Field("_id")
    private String id;
    private String name;
    private String city;
    private GeoJsonPoint location;

    /** {_id, name, city}: for users and applications. */
    public static ShelterSummary of(Shelter shelter) {
        return ShelterSummary.builder()
                .id(shelter.getId())
                .name(shelter.getName())
                .city(shelter.getAddress() == null ? null : shelter.getAddress().getCity())
                .build();
    }

    /** {_id, name, city, location}: for animals. */
    public static ShelterSummary withLocation(Shelter shelter) {
        ShelterSummary summary = of(shelter);
        summary.setLocation(shelter.getLocation());
        return summary;
    }

    /** Copy of another summary without the location: from an animal's copy to an application. */
    public static ShelterSummary of(ShelterSummary other) {
        return ShelterSummary.builder().id(other.getId()).name(other.getName()).city(other.getCity()).build();
    }
}
