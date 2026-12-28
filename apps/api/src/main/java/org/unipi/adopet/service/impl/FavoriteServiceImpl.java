package org.unipi.adopet.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.mongodb.client.result.UpdateResult;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.dto.response.MatchBreakdownResponse;
import org.unipi.adopet.dto.response.MatchResponse;
import org.unipi.adopet.mapper.AnimalMapper;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.User;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.UserRepository;
import org.unipi.adopet.repository.redis.RecommendationCache;
import org.unipi.adopet.service.FavoriteService;
import org.unipi.adopet.service.exception.ConflictException;
import org.unipi.adopet.service.exception.NotFoundException;
import org.unipi.adopet.sync.GraphOutboxWriter;
import org.unipi.adopet.util.AfterCommit;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private static final int MAX_FAVORITES = 100;

    private final UserRepository userRepository;
    private final AnimalRepository animalRepository;
    private final MongoTemplate mongo;
    private final GraphOutboxWriter graphOutboxWriter;
    private final RecommendationCache recommendationCache;
    private final MatchScoreCalculator calculator;
    private final AnimalMapper animalMapper;

    @Override
    public List<MatchResponse> list(String userId) {
        User adopter = loadUser(userId);
        List<String> ids = new ArrayList<>(adopter.getFavorites());
        Collections.reverse(ids);                                  // newest first
        Map<String, Animal> byId = animalRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Animal::getId, Function.identity()));
        return ids.stream()
                .filter(byId::containsKey)
                .map(id -> {
                    Animal animal = byId.get(id);
                    Integer score = calculator.score(adopter.getAdopterProfile(), animal)
                            .filter(result -> !result.excluded())
                            .map(MatchBreakdownResponse::score)
                            .orElse(null);
                    return new MatchResponse(animalMapper.toSummary(animal), score);
                })
                .toList();
    }

    @Override
    @Transactional
    public void save(String userId, String animalId) {
        if (!animalRepository.existsById(animalId)) {
            throw new NotFoundException("Animal " + animalId + " not found");
        }
        UpdateResult result = mongo.updateFirst(
                Query.query(Criteria.where("_id").is(userId)
                        .and("favorites").ne(animalId)
                        .and("favorites." + (MAX_FAVORITES - 1)).exists(false)),     // fewer than 100 saved
                new Update().push("favorites", animalId),
                User.class);
        if (result.getModifiedCount() == 0) {
            if (loadUser(userId).getFavorites().contains(animalId)) {
                return;                                                          // already saved
            }
            throw new ConflictException("You can save up to " + MAX_FAVORITES + " animals");
        }
        graphOutboxWriter.favoriteAdded(userId, animalId);
        AfterCommit.run(() -> recommendationCache.evictAll(userId));
    }

    @Override
    @Transactional
    public void unsave(String userId, String animalId) {
        UpdateResult result = mongo.updateFirst(
                Query.query(Criteria.where("_id").is(userId).and("favorites").is(animalId)),
                new Update().pull("favorites", animalId),
                User.class);
        if (result.getModifiedCount() == 1) {
            graphOutboxWriter.favoriteRemoved(userId, animalId);
            AfterCommit.run(() -> recommendationCache.evictAll(userId));
        }
    }

    private User loadUser(String userId) {
        return userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
    }
}
