package org.unipi.adopet.service;

import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import org.unipi.adopet.dto.request.AnimalRequest;
import org.unipi.adopet.dto.response.AnimalDetailResponse;
import org.unipi.adopet.dto.response.AnimalSummaryResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.security.AuthenticatedUser;

public interface StaffAnimalService {

    PageResponse<AnimalSummaryResponse> list(AuthenticatedUser staff, AnimalStatus status, Pageable pageable);

    AnimalDetailResponse get(AuthenticatedUser staff, String animalId);

    AnimalDetailResponse create(AuthenticatedUser staff, AnimalRequest request);

    AnimalDetailResponse update(AuthenticatedUser staff, String animalId, AnimalRequest request);

    AnimalDetailResponse addPhoto(AuthenticatedUser staff, String animalId, MultipartFile file);

    void deletePhoto(AuthenticatedUser staff, String animalId, String key);
}
