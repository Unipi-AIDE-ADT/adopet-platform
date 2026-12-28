package org.unipi.adopet.service;

import org.springframework.data.domain.Pageable;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.dto.response.AnimalDetailResponse;
import org.unipi.adopet.dto.response.AnimalSummaryResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.security.AuthenticatedUser;

public interface AnimalService {

    PageResponse<AnimalSummaryResponse> search(AnimalSearchRequest filters, Pageable pageable);

    /** user is null for guests. */
    AnimalDetailResponse detail(String animalId, AuthenticatedUser user);
}
