package org.unipi.adopet.mapper;

import org.springframework.stereotype.Component;
import org.unipi.adopet.dto.response.ShelterResponse;
import org.unipi.adopet.model.Shelter;
import java.util.HashSet;

import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.unipi.adopet.dto.request.ShelterRequest;
import org.unipi.adopet.model.embedded.Address;
import org.unipi.adopet.model.embedded.Contact;


@Component
public class ShelterMapper {

    public ShelterResponse toResponse(Shelter shelter) {
        return new ShelterResponse(
                shelter.getId(), shelter.getName(), shelter.getAddress(), shelter.getContact(),
                shelter.getLocation() == null ? null : shelter.getLocation().getY(),
                shelter.getLocation() == null ? null : shelter.getLocation().getX(),
                shelter.getSpeciesAccepted(), shelter.getCapacity());
    }
    /** Copies the form into the shelter; the id is left alone. */
    public void copyInto(ShelterRequest r, Shelter shelter) {
        shelter.setName(r.name().trim());
        shelter.setAddress(Address.builder()
                .street(r.address().street())
                .city(r.address().city().trim())
                .province(r.address().province())
                .zipCode(r.address().zipCode())
                .country(r.address().country())
                .build());
        shelter.setLocation(new GeoJsonPoint(r.longitude(), r.latitude()));     // longitude first
        shelter.setContact(r.contact() == null ? null
                : Contact.builder().email(r.contact().email()).phone(r.contact().phone()).website(r.contact().website()).build());
        shelter.setCapacity(r.capacity());
        shelter.setSpeciesAccepted(new HashSet<>(r.speciesAccepted()));
    }

}
