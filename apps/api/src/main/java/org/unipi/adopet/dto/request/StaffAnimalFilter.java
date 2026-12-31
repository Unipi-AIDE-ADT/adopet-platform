package org.unipi.adopet.dto.request;

import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Species;

/** Filters of the staff animal list. q is part of the name, the breed or the id. A filter that is null is not used. */
public record StaffAnimalFilter(String q, Species species, AnimalStatus status) {
}
