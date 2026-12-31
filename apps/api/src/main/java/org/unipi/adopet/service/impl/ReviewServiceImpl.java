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
}
