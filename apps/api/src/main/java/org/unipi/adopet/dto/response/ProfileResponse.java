package org.unipi.adopet.dto.response;

import org.unipi.adopet.dto.request.ProfileRequest;

/** complete = the profile has enough to compute match scores and to apply. */
public record ProfileResponse(String name, String email, boolean complete, ProfileRequest profile) {
}
