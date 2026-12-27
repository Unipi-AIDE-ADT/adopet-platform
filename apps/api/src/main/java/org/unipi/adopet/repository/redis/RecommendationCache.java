package org.unipi.adopet.repository.redis;

import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.unipi.adopet.dto.response.RecommendationResponse;
import tools.jackson.databind.ObjectMapper;

/** adopet:recommendation:{userId}:{list} - a recommendation list, as a Redis list of JSON items. */
@Component
@RequiredArgsConstructor
public class RecommendationCache {

    public static final List<String> LISTS = List.of("for-you", "also-liked");

    private final StringRedisTemplate redis;
    private final ObjectMapper json;

    public void save(String userId, String list, List<RecommendationResponse> items) {
        String key = RedisKeys.rec(userId, list);
        redis.delete(key);
        if (items.isEmpty()) {
            return;
        }
        redis.opsForList().rightPushAll(key, items.stream().map(json::writeValueAsString).toList());
        redis.expire(key, RedisKeys.REC_TTL);
    }

    public Optional<List<RecommendationResponse>> find(String userId, String list) {
        List<String> values = redis.opsForList().range(RedisKeys.rec(userId, list), 0, -1);
        if (values == null || values.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(values.stream().map(v -> json.readValue(v, RecommendationResponse.class)).toList());
    }

    public void evictAll(String userId) {
        redis.delete(LISTS.stream().map(list -> RedisKeys.rec(userId, list)).toList());
    }
}



// package org.unipi.adopet.repository.redis;

// public class RecommendationCache {
// }
