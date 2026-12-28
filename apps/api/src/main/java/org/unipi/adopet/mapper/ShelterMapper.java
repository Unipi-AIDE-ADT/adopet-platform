package org.unipi.adopet.mapper;

import org.springframework.stereotype.Component;
import org.unipi.adopet.dto.response.ShelterResponse;
import org.unipi.adopet.model.Shelter;

@Component
public class ShelterMapper {

    public ShelterResponse toResponse(Shelter shelter) {
        return new ShelterResponse(
                shelter.getId(), shelter.getName(), shelter.getAddress(), shelter.getContact(),
                shelter.getLocation() == null ? null : shelter.getLocation().getY(),
                shelter.getLocation() == null ? null : shelter.getLocation().getX(),
                shelter.getSpeciesAccepted(), shelter.getCapacity());
    }
}
