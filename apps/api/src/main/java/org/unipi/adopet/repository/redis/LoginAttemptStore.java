package org.unipi.adopet.repository.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** adopet:login:fail:{email} - failed sign-ins; five block the email for 15 minutes. */
@Component
@RequiredArgsConstructor
public class LoginAttemptStore {

    private static final int MAX_FAILURES = 5;

    private final StringRedisTemplate redis;

    public boolean isBlocked(String email) {
        String value = redis.opsForValue().get(RedisKeys.loginFail(email));
        return value != null && Integer.parseInt(value) >= MAX_FAILURES;
    }

    public void recordFailure(String email) {
        String key = RedisKeys.loginFail(email);
        Long failures = redis.opsForValue().increment(key);
        if (failures != null && (failures == 1 || failures >= MAX_FAILURES)) {
            redis.expire(key, RedisKeys.LOGIN_FAIL_TTL);
        }
    }

    public void reset(String email) {
        redis.delete(RedisKeys.loginFail(email));
    }
}



// package org.unipi.adopet.repository.redis;

// public class LoginAttemptStore {
// }
