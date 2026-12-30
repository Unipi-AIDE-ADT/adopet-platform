package org.unipi.adopet.service.impl;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.dto.request.SubmitApplicationRequest;
import org.unipi.adopet.dto.response.ApplicationResponse;
import org.unipi.adopet.dto.response.SubmitApplicationResponse;
import org.unipi.adopet.mapper.ApplicationMapper;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.Application;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.model.embedded.AdopterSnapshot;
import org.unipi.adopet.model.embedded.AnimalSnapshot;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.embedded.StatusChange;
import org.unipi.adopet.model.enums.ApplicationStatus;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.ApplicationRepository;
import org.unipi.adopet.repository.mongodb.UserRepository;
import org.unipi.adopet.repository.redis.AnimalCache;
import org.unipi.adopet.repository.redis.DashboardCache;
import org.unipi.adopet.repository.redis.SearchCache;
import org.unipi.adopet.service.ApplicationService;
import org.unipi.adopet.service.exception.ConflictException;
import org.unipi.adopet.service.exception.NotFoundException;
import org.unipi.adopet.util.AfterCommit;
import org.unipi.adopet.util.Statuses;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final UserRepository userRepository;
    private final AnimalRepository animalRepository;
    private final ApplicationRepository applicationRepository;
    private final AnimalReservations animalReservations;
    private final AnimalCache animalCache;
    private final SearchCache searchCache;
    private final DashboardCache dashboardCache;
    private final ApplicationMapper applicationMapper;


    @Override
    @Transactional
    public SubmitApplicationResponse submit(String userId, SubmitApplicationRequest request) {
        User adopter = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        AdopterProfile profile = adopter.getAdopterProfile();
        if (!MatchScoreCalculator.isComplete(profile)) {
            throw new ConflictException("Complete your home profile before applying");
        }
        Animal animal = animalRepository.findById(request.animalId())
                .orElseThrow(() -> new NotFoundException("Animal " + request.animalId() + " not found"));
        if (!Statuses.ADOPTABLE.contains(animal.getStatus())) {
            throw new ConflictException("This animal is no longer available for adoption");
        }

        Instant now = Instant.now();
        Application application = Application.builder()
                .status(ApplicationStatus.PENDING)
                .createdAt(now)
                .message(request.message())
                .shelter(ShelterSummary.of(animal.getShelter()))
                .adopter(AdopterSnapshot.builder().id(adopter.getId()).name(adopter.getName()).profile(profile).build())
                .animal(AnimalSnapshot.of(animal))
                .history(new ArrayList<>(List.of(
                        StatusChange.builder().status(ApplicationStatus.PENDING).at(now).by(userId).build())))
                .build();

        Application saved;
        try {
            saved = applicationRepository.insert(application);
        } catch (DuplicateKeyException e) {
            throw new ConflictException("You already have an open application for this animal");
        }
        animalReservations.reserve(animal.getId());

        String animalId = animal.getId();
        String shelterId = animal.getShelter().getId();
        String applicationId = saved.getId();
        AfterCommit.run(() -> {
            log.info("Application {} submitted: adopter {}, animal {}, shelter {}", applicationId, userId, animalId, shelterId);
            animalCache.evict(animalId);
            searchCache.invalidateAll();
            dashboardCache.evict(shelterId);
        });

        Integer maxAlone = animal.getRequirements() == null ? null : animal.getRequirements().getMaxHoursAlone();
        boolean warning = maxAlone != null && profile.getHoursAwayDaily() > maxAlone;
        return new SubmitApplicationResponse(saved.getId(), warning);
    }

    @Override
    public List<ApplicationResponse> mine(String userId) {
        return applicationRepository.findByAdopter(userId).stream().map(applicationMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public void withdraw(String userId, String applicationId) {
        if (applicationRepository.withdraw(applicationId, userId, Instant.now()) == 0) {
            throw new ConflictException("Only your pending applications can be withdrawn");
        }
        Application withdrawn = applicationRepository.findById(applicationId).orElseThrow();
        String animalId = withdrawn.getAnimal().getId();
        String shelterId = withdrawn.getShelter().getId();
        animalReservations.releaseIfNoPending(animalId);

        AfterCommit.run(() -> {
            log.info("Application {} withdrawn: adopter {}, animal {}", applicationId, userId, animalId);
            animalCache.evict(animalId);
            searchCache.invalidateAll();
            dashboardCache.evict(shelterId);
        });
    }
    @Override
    public List<ApplicationResponse> adoptions(String userId) {
        return applicationRepository.findAdoptions(userId).stream().map(applicationMapper::toResponse).toList();
    }

}
