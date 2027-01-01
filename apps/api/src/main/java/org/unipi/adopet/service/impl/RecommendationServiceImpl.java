package org.unipi.adopet.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.unipi.adopet.dto.response.RecommendationResponse;
import org.unipi.adopet.dto.response.RecommendedAnimalResponse;
import org.unipi.adopet.dto.response.TasteResponse;
import org.unipi.adopet.mapper.AnimalMapper;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.neo4j.AnimalNodeRepository;
import org.unipi.adopet.repository.redis.RecommendationCache;
import org.unipi.adopet.service.RecommendationService;
import org.unipi.adopet.util.Statuses;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private static final int LIMIT = 12;

    private final AnimalNodeRepository animalNodeRepository;
    private final AnimalRepository animalRepository;
    private final RecommendationCache recommendationCache;
    private final AnimalMapper animalMapper;

    @Override
    public List<RecommendedAnimalResponse> forYou(String userId) {
        return toCards(cachedRows(userId, "for-you", RecommendationResponse.class,
                () -> animalNodeRepository.forYou(userId, LIMIT)));
    }

    @Override
    public List<RecommendedAnimalResponse> alsoLiked(String userId) {
        return toCards(cachedRows(userId, "also-liked", RecommendationResponse.class,
                () -> animalNodeRepository.alsoLiked(userId, LIMIT)));
    }

    @Override
    public List<TasteResponse> adoptersLikeYou(String userId) {
        return cachedRows(userId, "adopters-like-you", TasteResponse.class,
                () -> animalNodeRepository.adoptersLikeYouAdopted(userId, 10));
    }

    /** The rows from Redis, or from Neo4j when they are not cached. Empty when Neo4j is down. */
    private <T> List<T> cachedRows(String userId, String list, Class<T> type, Supplier<List<T>> query) {
        Optional<List<T>> cached = recommendationCache.find(userId, list, type);
        if (cached.isPresent()) {
            return cached.get();
        }
        try {
            List<T> rows = query.get();
            recommendationCache.save(userId, list, rows);
            return rows;
        } catch (RuntimeException e) {
            log.warn("Neo4j unavailable for {} recommendations: {}", list, e.getMessage());
            return List.of();
        }
    }

    /** Turns the rows into animal cards, which are always read fresh from MongoDB. */
    private List<RecommendedAnimalResponse> toCards(List<RecommendationResponse> rows) {
        List<String> ids = rows.stream().map(RecommendationResponse::animalId).toList();
        Map<String, Animal> byId = animalRepository.findAllById(ids).stream()
                .filter(a -> Statuses.ADOPTABLE.contains(a.getStatus()))
                .collect(Collectors.toMap(Animal::getId, Function.identity()));
        return rows.stream()
                .filter(r -> byId.containsKey(r.animalId()))
                .map(r -> new RecommendedAnimalResponse(animalMapper.toSummary(byId.get(r.animalId())), r.score(), r.reasons()))
                .toList();
    }
}
