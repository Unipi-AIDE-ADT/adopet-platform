package org.unipi.adopet.dto.response;

import java.util.Set;

import org.unipi.adopet.model.embedded.Address;
import org.unipi.adopet.model.embedded.Contact;
import org.unipi.adopet.model.enums.Species;

public record ShelterResponse(
        String id, String name, Address address, Contact contact,
        Double lat, Double lng, Set<Species> speciesAccepted, int capacity) {
}
