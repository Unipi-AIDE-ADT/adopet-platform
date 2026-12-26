package org.unipi.adopet.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.Application;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.ApplicationRepository;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.service.exception.ForbiddenException;
import org.unipi.adopet.service.exception.NotFoundException;

/** "Own shelter only": loads a document and checks its shelter copy against the signed-in staff member. */
@Component
@RequiredArgsConstructor
public class ShelterAccess {

    private final AnimalRepository animalRepository;
    private final ApplicationRepository applicationRepository;

    public Animal loadOwnAnimal(String animalId, AuthenticatedUser staff) {
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new NotFoundException("Animal " + animalId + " not found"));
        if (!animal.getShelter().getId().equals(staff.shelterId())) {
            throw new ForbiddenException("This animal belongs to another shelter");
        }
        return animal;
    }

    public Application loadOwnApplication(String applicationId, AuthenticatedUser staff) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("Application " + applicationId + " not found"));
        if (!application.getShelter().getId().equals(staff.shelterId())) {
            throw new ForbiddenException("This application belongs to another shelter");
        }
        return application;
    }
}
