package org.unipi.adopet.repository.redis;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * adopet:lock:application:{applicationId} - who is reviewing an application.
 * When Redis fails, reviewing continues without locks: MongoDB still accepts only one decision.
 */
@Component
@RequiredArgsConstructor
public class ReviewLockStore {

    private final StringRedisTemplate redis;

    /** False only when a colleague is reviewing this application. */
    public boolean acquire(String applicationId, String staffId) {
        String key = RedisKeys.reviewLock(applicationId);
        return SafeCache.read(() -> takeIfFree(key, staffId) || renewIfMine(key, staffId), true);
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

    /** Deletes the lock only if it is still mine. Redis checks and deletes in one command (DELEX, Redis 8.4 or newer). */
    public void release(String applicationId, String staffId) {
        SafeCache.write(() -> redis.compareAndDelete(RedisKeys.reviewLock(applicationId), staffId));
    }

    /** Redis lets only one caller create the key, even when two click at the same moment. */
    private boolean takeIfFree(String key, String staffId) {
        return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(key, staffId, RedisKeys.REVIEW_LOCK_TTL));
    }

    /** The same reviewer opens the page again: the full time starts again. */
    private boolean renewIfMine(String key, String staffId) {
        if (!staffId.equals(redis.opsForValue().get(key))) {
            return false;
        }
        redis.expire(key, RedisKeys.REVIEW_LOCK_TTL);
        return true;
    }
}
