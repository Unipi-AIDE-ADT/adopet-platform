package org.unipi.adopet.repository.redis;

import java.util.List;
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

    public Optional<String> holder(String applicationId) {
        return Optional.ofNullable(redis.opsForValue().get(RedisKeys.reviewLock(applicationId)));
    }

    public void release(String applicationId, String staffId) {
        redis.execute(RELEASE_IF_OWNER, List.of(RedisKeys.reviewLock(applicationId)), staffId);
    }
}



// package org.unipi.adopet.repository.redis;

// public class ReviewLockStore {
// }
