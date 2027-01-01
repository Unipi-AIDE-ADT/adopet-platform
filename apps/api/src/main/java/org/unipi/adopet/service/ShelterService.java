package org.unipi.adopet.service;

import java.util.List;

import org.unipi.adopet.dto.request.ShelterRequest;
import org.unipi.adopet.dto.response.AdminShelterResponse;
import org.unipi.adopet.dto.response.ShelterResponse;

public interface ShelterService {

    ShelterResponse get(String shelterId);

    List<AdminShelterResponse> listForAdmin();

    ShelterResponse create(ShelterRequest request);

    ShelterResponse update(String shelterId, ShelterRequest request);
}
