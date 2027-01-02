package org.unipi.adopet.repository.redis;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

/** adopet:match:{userId} - animal ids scored by match %, as a sorted set. */
@Component
@RequiredArgsConstructor
public class MatchListStore {

    private final StringRedisTemplate redis;

    public void save(String userId, Map<String, Double> scoresByAnimalId) {
        String key = RedisKeys.match(userId);
        redis.delete(key);
        if (scoresByAnimalId.isEmpty()) {
            return;
        }
        Set<ZSetOperations.TypedTuple<String>> tuples = scoresByAnimalId.entrySet().stream()
                .map(e -> ZSetOperations.TypedTuple.of(e.getKey(), e.getValue()))
                .collect(Collectors.toSet());
        redis.opsForZSet().add(key, tuples);
        redis.expire(key, RedisKeys.MATCH_TTL);
    }

    /** Animal ids with their score, best first. Empty when nothing is cached. */
    public List<ZSetOperations.TypedTuple<String>> page(String userId, int page, int size) {
        long start = (long) page * size;
        Set<ZSetOperations.TypedTuple<String>> result =
                redis.opsForZSet().reverseRangeWithScores(RedisKeys.match(userId), start, start + size - 1);
        return result == null ? List.of() : new ArrayList<>(result);
    }

    public long size(String userId) {
        Long size = redis.opsForZSet().zCard(RedisKeys.match(userId));
        return size == null ? 0 : size;
    }

    public boolean exists(String userId) {
        return Boolean.TRUE.equals(redis.hasKey(RedisKeys.match(userId)));
    }

    /** Runs after a commit, so it must not fail: the change is already saved. */
    public void evict(String userId) {
        SafeCache.write(() -> redis.delete(RedisKeys.match(userId)));
    }
}
