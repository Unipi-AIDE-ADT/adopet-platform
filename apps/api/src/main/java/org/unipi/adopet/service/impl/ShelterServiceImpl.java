package org.unipi.adopet.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.unipi.adopet.dto.response.ShelterResponse;
import org.unipi.adopet.mapper.ShelterMapper;
import org.unipi.adopet.repository.mongodb.ShelterRepository;
import org.unipi.adopet.service.ShelterService;
import org.unipi.adopet.service.exception.NotFoundException;

@Service
@RequiredArgsConstructor
public class ShelterServiceImpl implements ShelterService {

    private final ShelterRepository shelterRepository;
    private final ShelterMapper shelterMapper;

    @Override
    public ShelterResponse get(String shelterId) {
        return shelterRepository.findById(shelterId)
                .map(shelterMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Shelter " + shelterId + " not found"));
    }
}
