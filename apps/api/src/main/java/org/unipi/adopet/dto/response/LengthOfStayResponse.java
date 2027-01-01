package org.unipi.adopet.dto.response;

import org.unipi.adopet.model.enums.Size;
import org.unipi.adopet.model.enums.Species;

/** size is null for animals without one. stays = how many finished stays the average is based on. */
public record LengthOfStayResponse(Species species, Size size, double averageDays, long stays) {
}
