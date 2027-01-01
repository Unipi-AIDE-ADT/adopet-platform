package org.unipi.adopet.repository.redis;

import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/** adopet:recommendation:{userId}:{list} - a recommendation list, as a Redis list of JSON items. */
@Component
@RequiredArgsConstructor
public class RecommendationCache {

    public static final List<String> LISTS = List.of("for-you", "also-liked", "adopters-like-you");

    private final StringRedisTemplate redis;
    private final ObjectMapper json;

    public <T> void save(String userId, String list, List<T> items) {
        String key = RedisKeys.rec(userId, list);
        List<String> values = items.stream().map(json::writeValueAsString).toList();
        SafeCache.write(() -> {
            redis.delete(key);
            if (!values.isEmpty()) {
                redis.opsForList().rightPushAll(key, values);
                redis.expire(key, RedisKeys.REC_TTL);
            }
        });
    }

    /** The cached list, its items read back as the given type. */
    public <T> Optional<List<T>> find(String userId, String list, Class<T> type) {
        List<String> values = SafeCache.read(
                () -> redis.opsForList().range(RedisKeys.rec(userId, list), 0, -1), List.of());
        if (values == null || values.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(values.stream().map(v -> json.readValue(v, type)).toList());
    }

    public void evictAll(String userId) {
        SafeCache.write(() -> redis.delete(LISTS.stream().map(list -> RedisKeys.rec(userId, list)).toList()));
    }
}