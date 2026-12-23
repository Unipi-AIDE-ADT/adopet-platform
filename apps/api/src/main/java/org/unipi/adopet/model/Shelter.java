package org.unipi.adopet.model;

import java.util.HashSet;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;
import org.unipi.adopet.model.embedded.Address;
import org.unipi.adopet.model.embedded.Contact;
import org.unipi.adopet.model.enums.Species;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("shelters")
public class Shelter {

    @MongoId(FieldType.STRING)
    private String id;
    private String name;
    private Address address;
    private GeoJsonPoint location;
    private Contact contact;
    @Builder.Default
    private Set<Species> speciesAccepted = new HashSet<>();
    private int capacity;
}
