package org.unipi.adopet.dto.response;

import java.util.List;

import org.unipi.adopet.dto.request.ProfileRequest;
import org.unipi.adopet.model.embedded.CareRequirements;

/** The review screen: the application, the household as submitted, and the animal as it is now. */
public record ApplicationReviewResponse(
        ApplicationResponse application,
        String adopterName,
        ProfileRequest household,
        AnimalSummaryResponse animal,
        CareRequirements requirements,
        List<FitCheckResponse> fitChecks) {
}
