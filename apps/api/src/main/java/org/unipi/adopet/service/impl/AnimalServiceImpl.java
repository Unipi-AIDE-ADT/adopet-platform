package org.unipi.adopet.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.dto.response.AnimalSummaryResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.mapper.AnimalMapper;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.redis.SearchCache;
import org.unipi.adopet.service.AnimalService;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class AnimalServiceImpl implements AnimalService {

    private static final TypeReference<PageResponse<AnimalSummaryResponse>> PAGE_TYPE = new TypeReference<>() {
    };

    private final AnimalRepository animalRepository;
    private final AnimalMapper animalMapper;
    private final SearchCache searchCache;
    private final ObjectMapper json;

    @Override
    public PageResponse<AnimalSummaryResponse> search(AnimalSearchRequest filters, Pageable pageable) {
        if (filters.hasDistance()) {
            return PageResponse.from(animalRepository.searchNear(filters, pageable)
                    .map(r -> animalMapper.toSummary(r.getContent(), r.getDistance().getValue())));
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

}
