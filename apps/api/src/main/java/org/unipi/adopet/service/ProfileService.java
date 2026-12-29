package org.unipi.adopet.service;

import org.unipi.adopet.dto.request.ProfileRequest;
import org.unipi.adopet.dto.response.ProfileResponse;

public interface ProfileService {

    ProfileResponse get(String userId);

    ProfileResponse update(String userId, ProfileRequest request);
}
