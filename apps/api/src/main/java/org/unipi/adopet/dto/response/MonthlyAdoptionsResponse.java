package org.unipi.adopet.dto.response;

import org.unipi.adopet.model.enums.Species;

/** month is "YYYY-MM". */
public record MonthlyAdoptionsResponse(String month, Species species, long adoptions) {
}
