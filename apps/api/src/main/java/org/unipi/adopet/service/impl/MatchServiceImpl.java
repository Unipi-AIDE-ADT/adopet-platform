package org.unipi.adopet.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.unipi.adopet.dto.response.MatchResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.mapper.AnimalMapper;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.UserRepository;
import org.unipi.adopet.repository.redis.MatchListStore;
import org.unipi.adopet.service.MatchService;
import org.unipi.adopet.service.exception.ConflictException;
import org.unipi.adopet.service.exception.NotFoundException;
import org.unipi.adopet.util.Statuses;

@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private final UserRepository userRepository;
    private final AnimalRepository animalRepository;
    private final MongoTemplate mongo;
    private final MatchListStore matchListStore;
    private final MatchScoreCalculator calculator;
    private final AnimalMapper animalMapper;

    @Override
    public PageResponse<MatchResponse> ranked(String userId, int page, int size) {
        if (!matchListStore.exists(userId)) {
            rebuild(userId);
        }
        List<ZSetOperations.TypedTuple<String>> entries = matchListStore.page(userId, page, size);
        List<String> ids = entries.stream().map(ZSetOperations.TypedTuple::getValue).toList();

        Map<String, Animal> animals = animalRepository.findAllById(ids).stream()
                .filter(a -> Statuses.ADOPTABLE.contains(a.getStatus()))
                .collect(Collectors.toMap(Animal::getId, Function.identity()));

        List<MatchResponse> content = entries.stream()
                .filter(e -> animals.containsKey(e.getValue()))
                .map(e -> new MatchResponse(animalMapper.toSummary(animals.get(e.getValue())), e.getScore().intValue()))
                .toList();
        return PageResponse.of(content, page, size, matchListStore.size(userId));
    }

    /** Scores every adoptable animal for this adopter and stores the ranking in Redis. */
    private void rebuild(String userId) {
        User adopter = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        AdopterProfile home = adopter.getAdopterProfile();
        if (!MatchScoreCalculator.isComplete(home)) {
            throw new ConflictException("Complete your home profile to see your matches");
        }
        Query adoptable = new Query(Criteria.where("status").in(Statuses.ADOPTABLE));
        adoptable.fields().include("species", "size", "birthDate", "traits", "requirements");

        Map<String, Double> scores = new HashMap<>();
        for (Animal animal : mongo.find(adoptable, Animal.class)) {
            calculator.score(home, animal)
                    .filter(result -> !result.excluded())
                    .ifPresent(result -> scores.put(animal.getId(), (double) result.score()));
        }
        matchListStore.save(userId, scores);
    }
}
