package org.unipi.adopet.repository.redis;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** adopet:search:{generation}:{hash} - one page of search results, as JSON. */
@Component
@RequiredArgsConstructor
public class SearchCache {

    private final StringRedisTemplate redis;

    public Optional<String> find(String filtersHash) {
        return SafeCache.read(
                () -> Optional.ofNullable(redis.opsForValue().get(RedisKeys.search(generation(), filtersHash))),
                Optional.empty());
    }

    public void save(String filtersHash, String pageJson) {
        SafeCache.write(() -> redis.opsForValue()
                .set(RedisKeys.search(generation(), filtersHash), pageJson, RedisKeys.SEARCH_TTL));
    }

    /** Makes every cached search page unreachable at once. */
    public void invalidateAll() {
        SafeCache.write(() -> redis.opsForValue().increment(RedisKeys.SEARCH_GENERATION));
    }

    private long generation() {
        String value = redis.opsForValue().get(RedisKeys.SEARCH_GENERATION);
        return value == null ? 0 : Long.parseLong(value);
    }
}
