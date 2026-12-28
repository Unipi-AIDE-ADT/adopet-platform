package org.unipi.adopet.repository.redis;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** adopet:dashboard:{shelterId} - dashboard numbers, as a hash. */
@Component
@RequiredArgsConstructor
public class DashboardCache {

    private final StringRedisTemplate redis;

    public void save(String shelterId, Map<String, String> fields) {
        String key = RedisKeys.dashboard(shelterId);
        SafeCache.write(() -> {
            redis.opsForHash().putAll(key, fields);
            redis.expire(key, RedisKeys.DASHBOARD_TTL);
        });
    }

    /** Empty map when nothing is cached. */
    public Map<Object, Object> find(String shelterId) {
        return SafeCache.read(() -> redis.opsForHash().entries(RedisKeys.dashboard(shelterId)), Map.of());
    }

    public void evict(String shelterId) {
        SafeCache.write(() -> redis.delete(RedisKeys.dashboard(shelterId)));
    }
}
