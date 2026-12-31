package org.unipi.adopet.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.unipi.adopet.dto.response.ApplicationReviewResponse;
import org.unipi.adopet.dto.response.ReviewQueueItemResponse;
import org.unipi.adopet.mapper.ApplicationMapper;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.Application;
import org.unipi.adopet.model.enums.ApplicationStatus;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.ApplicationRepository;
import org.unipi.adopet.repository.redis.ReviewLockStore;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.service.ReviewService;
import org.unipi.adopet.service.exception.ConflictException;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.repository.redis.AnimalCache;
import org.unipi.adopet.repository.redis.DashboardCache;
import org.unipi.adopet.repository.redis.MatchListStore;
import org.unipi.adopet.repository.redis.RecommendationCache;
import org.unipi.adopet.repository.redis.SearchCache;
import org.unipi.adopet.service.exception.BadRequestException;
import org.unipi.adopet.sync.GraphOutboxWriter;
import org.unipi.adopet.util.AfterCommit;
import org.unipi.adopet.util.Statuses;
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private static final Duration OVERDUE_AFTER = Duration.ofHours(48);

    private final ApplicationRepository applicationRepository;
    private final AnimalRepository animalRepository;
    private final ShelterAccess shelterAccess;
    private final ApplicationMapper applicationMapper;
    private final ReviewLockStore reviewLockStore;
    private final FitCheckCalculator fitCheckCalculator;
    private final GraphOutboxWriter graphOutboxWriter;
    private final AnimalReservations animalReservations;
    private final DashboardCache dashboardCache;
    private final AnimalCache animalCache;
    private final SearchCache searchCache;
    private final MatchListStore matchListStore;
    private final RecommendationCache recommendationCache;

    @Override
    public List<ReviewQueueItemResponse> queue(AuthenticatedUser staff) {
        Instant overdueBefore = Instant.now().minus(OVERDUE_AFTER);
        List<Application> pending = applicationRepository.findPending(staff.shelterId());
        Map<String, String> reviewers = reviewLockStore.holders(pending.stream().map(Application::getId).toList());
        return pending.stream()
                .map(a -> {
                    String reviewer = reviewers.get(a.getId());
                    boolean withColleague = reviewer != null && !reviewer.equals(staff.id());
                    return applicationMapper.toQueueItem(a, overdueBefore, withColleague);
                })
                .toList();
    }

    @Override
    public ApplicationReviewResponse open(AuthenticatedUser staff, String applicationId) {
        Application application = shelterAccess.loadOwnApplication(applicationId, staff);
        if (application.getStatus() == ApplicationStatus.PENDING
                && !reviewLockStore.acquire(applicationId, staff.id())) {
            throw new ConflictException("A colleague is reviewing this application");
        }
        Animal animal = animalRepository.findById(application.getAnimal().getId()).orElse(null);
        return applicationMapper.toReview(application, animal,
                fitCheckCalculator.check(application.getAdopter().getProfile(), animal));
    }

    @Override
    public void release(AuthenticatedUser staff, String applicationId) {
        reviewLockStore.release(applicationId, staff.id());
    }

    @Override
    @Transactional
    public void approve(AuthenticatedUser staff, String applicationId, String note) {
        Instant now = Instant.now();

        // 1. The application: only if still pending and in this shelter.
        Application application = decide(staff, applicationId, ApplicationStatus.APPROVED, note, now);
        String animalId = application.getAnimal().getId();
        String adopterId = application.getAdopter().getId();

        // 2. The animal: only if still adoptable; close the open stay.
        if (animalRepository.adopt(animalId, Statuses.ADOPTABLE, now) == 0) {
            throw new ConflictException("This animal can no longer be adopted");      // undoes step 1
        }

        // 3. Every other pending application for this animal.
        applicationRepository.rejectPending(animalId, "The animal was adopted by another applicant", staff.id(), now);

        // 4. The change for Neo4j, in the same transaction.
        graphOutboxWriter.adoption(adopterId, animalId, LocalDate.now(ZoneOffset.UTC));

        String shelterId = staff.shelterId();
        AfterCommit.run(() -> {
            reviewLockStore.release(applicationId, staff.id());
            dashboardCache.evict(shelterId);
            animalCache.evict(animalId);
            searchCache.invalidateAll();
            matchListStore.evict(adopterId);
            recommendationCache.evictAll(adopterId);
        });
    }

    @Override
    @Transactional
    public void reject(AuthenticatedUser staff, String applicationId, String note) {
        if (note == null || note.isBlank()) {
            throw new BadRequestException("A note is required when rejecting");
        }
        Application application = decide(staff, applicationId, ApplicationStatus.REJECTED, note, Instant.now());
        String animalId = application.getAnimal().getId();
        animalReservations.releaseIfNoPending(animalId);

        String shelterId = staff.shelterId();
        AfterCommit.run(() -> {
            reviewLockStore.release(applicationId, staff.id());
            dashboardCache.evict(shelterId);
            animalCache.evict(animalId);
            searchCache.invalidateAll();
        });
    }

    /** Runs inside the caller's transaction. */
    private Application decide(AuthenticatedUser staff, String applicationId, ApplicationStatus decision,
                               String note, Instant now) {
        if (applicationRepository.decide(applicationId, staff.shelterId(), decision, note, staff.id(), now) == 0) {
            throw new ConflictException("This application is no longer pending");
        }
        return applicationRepository.findById(applicationId).orElseThrow();
    }

}
