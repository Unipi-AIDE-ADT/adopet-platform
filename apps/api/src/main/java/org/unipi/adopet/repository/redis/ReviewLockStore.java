package org.unipi.adopet.repository.redis;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

/** adopet:lock:application:{applicationId} - who is reviewing an application. */
@Component
@RequiredArgsConstructor
public class ReviewLockStore {

    private static final RedisScript<Long> RELEASE_IF_OWNER = RedisScript.of("""
            if redis.call('GET', KEYS[1]) == ARGV[1] then
                return redis.call('DEL', KEYS[1])
            end
            return 0
            """, Long.class);

    private final StringRedisTemplate redis;

    /** True if this staff member now holds the lock (or already held it). */
    public boolean acquire(String applicationId, String staffId) {
        String key = RedisKeys.reviewLock(applicationId);
        Boolean acquired = redis.opsForValue().setIfAbsent(key, staffId, RedisKeys.REVIEW_LOCK_TTL);
        if (Boolean.TRUE.equals(acquired)) {
            return true;
        }
        return staffId.equals(redis.opsForValue().get(key));
    }

    /** Who is reviewing each of these applications, by application id. Those that nobody reviews are left out. */
    public Map<String, String> holders(List<String> applicationIds) {
        if (applicationIds.isEmpty()) {
            return Map.of();                                    // MGET needs at least one key
        }
        List<String> keys = applicationIds.stream().map(RedisKeys::reviewLock).toList();
        List<String> values = SafeCache.read(() -> redis.opsForValue().multiGet(keys), List.of());
        Map<String, String> holders = new HashMap<>();
        for (int i = 0; i < values.size(); i++) {
            if (values.get(i) != null) {
                holders.put(applicationIds.get(i), values.get(i));
            }
        }
        return holders;
    }


    public void release(String applicationId, String staffId) {
        redis.execute(RELEASE_IF_OWNER, List.of(RedisKeys.reviewLock(applicationId)), staffId);
    }
}