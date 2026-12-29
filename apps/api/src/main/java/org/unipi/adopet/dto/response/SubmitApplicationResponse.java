package org.unipi.adopet.dto.response;

/** hoursAloneWarning: the adopter is away longer than the animal may be alone. */
public record SubmitApplicationResponse(String applicationId, boolean hoursAloneWarning) {
}
