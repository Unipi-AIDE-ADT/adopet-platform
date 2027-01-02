package org.unipi.adopet.repository.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.unipi.adopet.dto.response.RecommendationResponse;
import tools.jackson.databind.json.JsonMapper;

/** Needs no database: nothing listens on the port, so every Redis command fails. */
class CachesWithoutRedisTest {

    private static final LettuceConnectionFactory NO_REDIS = new LettuceConnectionFactory("localhost", 1);
    private static StringRedisTemplate redis;

    @BeforeAll
    static void connect() {
        NO_REDIS.afterPropertiesSet();
        NO_REDIS.start();
        redis = new StringRedisTemplate(NO_REDIS);
    }

    @AfterAll
    static void disconnect() {
        NO_REDIS.destroy();
    }

    @Test
    void readsFindNothing() {
        assertThat(new AnimalCache(redis).find("A1")).isEmpty();
        assertThat(new SearchCache(redis).find("hash")).isEmpty();
        assertThat(new DashboardCache(redis).find("S1")).isEmpty();
        assertThat(recommendations().find("u1", "for-you", RecommendationResponse.class)).isEmpty();
    }

    @Test
    void writesAndDeletesDoNotFail() {
        assertThatCode(() -> {
            new AnimalCache(redis).save("A1", "{}");
            new AnimalCache(redis).evict("A1");
            new SearchCache(redis).save("hash", "{}");
            new SearchCache(redis).invalidateAll();
            new DashboardCache(redis).save("S1", Map.of("inShelter", "3"));
            new DashboardCache(redis).evict("S1");
            recommendations().save("u1", "for-you", List.of(new RecommendationResponse("A1", 3, List.of("reason"))));
            recommendations().evictAll("u1");
            new MatchListStore(redis).evict("u1");
        }).doesNotThrowAnyException();
    }

    @Test
    void reviewingContinuesWithoutLocks() {
        ReviewLockStore locks = new ReviewLockStore(redis);

        assertThat(locks.acquire("app", "staff-1")).isTrue();
        assertThat(locks.holders(List.of("app"))).isEmpty();
        assertThatCode(() -> locks.release("app", "staff-1")).doesNotThrowAnyException();
    }


    private static RecommendationCache recommendations() {
        return new RecommendationCache(redis, JsonMapper.builder().build());
    }


}
