package org.unipi.adopet.service.impl;

import java.util.Set;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.dto.request.ProfileRequest;
import org.unipi.adopet.dto.response.ProfileResponse;
import org.unipi.adopet.mapper.UserMapper;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.model.enums.Trait;
import org.unipi.adopet.repository.mongodb.UserRepository;
import org.unipi.adopet.repository.redis.MatchListStore;
import org.unipi.adopet.repository.redis.RecommendationCache;
import org.unipi.adopet.service.ProfileService;
import org.unipi.adopet.service.exception.BadRequestException;
import org.unipi.adopet.service.exception.NotFoundException;
import org.unipi.adopet.sync.GraphOutboxWriter;
import org.unipi.adopet.util.AfterCommit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final GraphOutboxWriter graphOutboxWriter;
    private final MatchListStore matchListStore;
    private final RecommendationCache recommendationCache;

    @Override
    public ProfileResponse get(String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        return new ProfileResponse(user.getName(), user.getEmail(),
                MatchScoreCalculator.isComplete(user.getAdopterProfile()),
                userMapper.toProfileInput(user.getAdopterProfile()));
    }

    @Override
    @Transactional
    public ProfileResponse update(String userId, ProfileRequest request) {
        var prefs = request.preferences();
        if (prefs != null && prefs.minAgeMonths() != null && prefs.maxAgeMonths() != null
                && prefs.minAgeMonths() > prefs.maxAgeMonths()) {
            throw new BadRequestException("Minimum age must not be above maximum age");
        }
        AdopterProfile profile = userMapper.toProfile(request);
        userRepository.replaceProfile(userId, profile);

        Set<Trait> traits = profile.getPreferences().getTraits();
        graphOutboxWriter.preferencesReplaced(userId, traits);
        AfterCommit.run(() -> {
            log.info("Home profile updated: user {}", userId);
            matchListStore.evict(userId);
            recommendationCache.evictAll(userId);
        });
        return get(userId);
    }
}
