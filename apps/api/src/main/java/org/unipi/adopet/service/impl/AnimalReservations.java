package org.unipi.adopet.service.impl;

import java.time.Instant;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.ApplicationStatus;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.ApplicationRepository;
import org.unipi.adopet.sync.GraphOutboxWriter;

/** Moves an animal between AVAILABLE and RESERVED. Call inside the caller's transaction. */
@Component
@RequiredArgsConstructor
public class AnimalReservations {

    private final AnimalRepository animalRepository;
    private final ApplicationRepository applicationRepository;
    private final GraphOutboxWriter graphOutboxWriter;

    /** AVAILABLE -> RESERVED. Does nothing if the animal is already reserved. */
    public void reserve(String animalId) {
        if (animalRepository.changeStatus(animalId, AnimalStatus.AVAILABLE, AnimalStatus.RESERVED, Instant.now()) == 1) {
            graphOutboxWriter.animalStatusChanged(animalId, AnimalStatus.RESERVED);
        }
    }

    /** RESERVED -> AVAILABLE, but only when no pending application is left. */
    public void releaseIfNoPending(String animalId) {
        if (applicationRepository.existsByAnimalIdAndStatus(animalId, ApplicationStatus.PENDING)) {
            return;
        }
        if (animalRepository.changeStatus(animalId, AnimalStatus.RESERVED, AnimalStatus.AVAILABLE, Instant.now()) == 1) {
            graphOutboxWriter.animalStatusChanged(animalId, AnimalStatus.AVAILABLE);
        }
    }
}
