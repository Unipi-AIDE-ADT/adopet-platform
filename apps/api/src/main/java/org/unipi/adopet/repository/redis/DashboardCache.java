// package org.unipi.adopet.repository.redis;

// public class DashboardCache {
// }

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
        redis.opsForHash().putAll(key, fields);
        redis.expire(key, RedisKeys.DASHBOARD_TTL);
    }

    /** Empty map when nothing is cached. */
    public Map<Object, Object> find(String shelterId) {
        return redis.opsForHash().entries(RedisKeys.dashboard(shelterId));
    }

    public void evict(String shelterId) {
        redis.delete(RedisKeys.dashboard(shelterId));
    }
}
