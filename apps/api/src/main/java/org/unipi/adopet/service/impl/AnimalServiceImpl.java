package org.unipi.adopet.service.impl;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.dto.response.AnimalDetailResponse;
import org.unipi.adopet.dto.response.AnimalSummaryResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.dto.response.RecommendationResponse;
import org.unipi.adopet.mapper.AnimalMapper;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.AdopterProfile;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.UserRepository;
import org.unipi.adopet.repository.neo4j.AnimalNodeRepository;
import org.unipi.adopet.repository.redis.AnimalCache;
import org.unipi.adopet.repository.redis.SearchCache;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.service.AnimalService;
import org.unipi.adopet.service.exception.NotFoundException;
import org.unipi.adopet.util.Statuses;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnimalServiceImpl implements AnimalService {

    private static final int SIMILAR_COUNT = 4;
    private static final TypeReference<PageResponse<AnimalSummaryResponse>> PAGE_TYPE = new TypeReference<>() {
    };

    private final AnimalRepository animalRepository;
    private final UserRepository userRepository;
    private final AnimalNodeRepository animalNodeRepository;
    private final AnimalMapper animalMapper;
    private final MatchScoreCalculator calculator;
    private final SearchCache searchCache;
    private final AnimalCache animalCache;
    private final ObjectMapper json;

    @Override
    public PageResponse<AnimalSummaryResponse> search(AnimalSearchRequest filters, Pageable pageable) {
        if (filters.hasDistance()) {
            return PageResponse.from(animalRepository.searchNear(filters, pageable)
                    .map(a -> animalMapper.toSummary(a.getContent(), a.getDistance().getValue())));
        }
        boolean cacheable = pageable.getPageNumber() < AnimalRepository.CACHED_PAGES;
        String hash = DigestUtils.md5DigestAsHex((filters + "|" + pageable).getBytes(StandardCharsets.UTF_8));
        if (cacheable) {
            Optional<String> cached = searchCache.find(hash);
            if (cached.isPresent()) {
                return json.readValue(cached.get(), PAGE_TYPE);
            }
        }
        PageResponse<AnimalSummaryResponse> page =
                PageResponse.from(animalRepository.search(filters, pageable).map(animalMapper::toSummary));
        if (cacheable) {
            searchCache.save(hash, json.writeValueAsString(page));
        }
        return page;
    }

    @Override
    public AnimalDetailResponse detail(String animalId, AuthenticatedUser user) {
        AnimalDetailResponse publicPart = animalCache.find(animalId)
                .map(cached -> json.readValue(cached, AnimalDetailResponse.class))
                .orElseGet(() -> buildPublicPart(animalId));

        if (user == null || user.role() != Role.ADOPTER) {
            return publicPart;
        }
        AdopterProfile home = userRepository.findById(user.id()).map(User::getAdopterProfile).orElse(null);
        return publicPart.withMatch(calculator.score(home, forScoring(publicPart)).orElse(null));
    }

    /** The fields the match calculation needs, taken from the cached page. */
    private static Animal forScoring(AnimalDetailResponse page) {
        return Animal.builder()
                .species(page.species()).size(page.size()).traits(page.traits())
                .requirements(page.requirements())
                .birthDate(page.ageMonths() == null ? null : LocalDate.now().minusMonths(page.ageMonths()))
                .build();
    }

    private AnimalDetailResponse buildPublicPart(String animalId) {
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new NotFoundException("Animal " + animalId + " not found"));

        List<AnimalSummaryResponse> similar;
        boolean complete = true;
        try {
            similar = summariesInOrder(animalNodeRepository.similar(animalId, SIMILAR_COUNT).stream()
                    .map(RecommendationResponse::animalId).toList());
        } catch (RuntimeException e) {
            log.warn("Similar animals unavailable for {}: {}", animalId, e.getMessage());
            similar = List.of();
            complete = false;
        }

        AnimalDetailResponse built = animalMapper.toDetail(animal, similar);
        if (complete) {
            animalCache.save(animalId, json.writeValueAsString(built));
        }
        return built;
    }

    /** Cards for the given ids, in the same order, skipping animals no longer adoptable. */
    private List<AnimalSummaryResponse> summariesInOrder(List<String> ids) {
        Map<String, Animal> byId = animalRepository.findAllById(ids).stream()
                .filter(a -> Statuses.ADOPTABLE.contains(a.getStatus()))
                .collect(Collectors.toMap(Animal::getId, Function.identity()));
        return ids.stream().filter(byId::containsKey).map(id -> animalMapper.toSummary(byId.get(id))).toList();
    }
}
