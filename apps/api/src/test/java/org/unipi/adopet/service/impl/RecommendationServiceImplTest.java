package org.unipi.adopet.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.unipi.adopet.dto.response.TasteResponse;
import org.unipi.adopet.repository.neo4j.AnimalNodeRepository;
import org.unipi.adopet.repository.redis.RecommendationCache;
import tools.jackson.databind.json.JsonMapper;

/** Needs no database: a Java list stands in for the Redis list. */
class RecommendationServiceImplTest {

    private static final List<TasteResponse> TASTES =
            List.of(new TasteResponse("BREED", "Beagle", 4), new TasteResponse("TRAIT", "CALM", 2));

    private final List<String> redisList = new ArrayList<>();
    private final AnimalNodeRepository graph = mock(AnimalNodeRepository.class);
    private RecommendationServiceImpl service;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        ListOperations<String, String> lists = mock(ListOperations.class);
        when(lists.range("adopet:recommendation:u1:adopters-like-you", 0, -1)).thenAnswer(call -> List.copyOf(redisList));
        when(lists.rightPushAll(anyString(), any(Collection.class))).thenAnswer(call -> {
            redisList.addAll(call.getArgument(1));
            return (long) redisList.size();
        });
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        when(redis.opsForList()).thenReturn(lists);
        service = new RecommendationServiceImpl(graph, null,
                new RecommendationCache(redis, JsonMapper.builder().build()), null);
    }

    @Test
    void secondRequestIsAnsweredByTheCache() {
        when(graph.adoptersLikeYouAdopted("u1", 10)).thenReturn(TASTES);

        assertThat(service.adoptersLikeYou("u1")).isEqualTo(TASTES);
        assertThat(service.adoptersLikeYou("u1")).isEqualTo(TASTES);

        verify(graph, times(1)).adoptersLikeYouAdopted("u1", 10);
    }

    @Test
    void nothingIsCachedWhenNeo4jFails() {
        when(graph.adoptersLikeYouAdopted(anyString(), anyInt())).thenThrow(new IllegalStateException("down"));

        assertThat(service.adoptersLikeYou("u1")).isEmpty();
        assertThat(redisList).isEmpty();
    }
}
