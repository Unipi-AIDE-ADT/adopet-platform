package org.unipi.adopet.service;

import org.springframework.data.domain.Pageable;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.dto.response.AnimalSummaryResponse;
import org.unipi.adopet.dto.response.PageResponse;

public interface AnimalService {

    PageResponse<AnimalSummaryResponse> search(AnimalSearchRequest filters, Pageable pageable);
}
