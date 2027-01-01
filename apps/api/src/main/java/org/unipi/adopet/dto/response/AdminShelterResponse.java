package org.unipi.adopet.dto.response;

import java.util.List;

/** A row of the admin's shelter list. occupancy = inShelter / capacity. */
public record AdminShelterResponse(ShelterResponse shelter, long inShelter, double occupancy, List<StaffRef> staff) {

    public record StaffRef(String id, String name, String email) {
    }
}
