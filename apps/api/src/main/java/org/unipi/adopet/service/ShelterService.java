package org.unipi.adopet.service;

import org.unipi.adopet.dto.response.ShelterResponse;

public interface ShelterService {

    ShelterResponse get(String shelterId);
}
