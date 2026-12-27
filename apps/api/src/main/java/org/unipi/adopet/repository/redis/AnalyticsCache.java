// package org.unipi.adopet.repository.redis;
// public class AnalyticsCache {
// }

package org.unipi.adopet.repository.redis;

import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** adopet:analytics:{scope}:{report} - one report as JSON. scope = shelter id, or "platform". */
@Component
@RequiredArgsConstructor
public class AnalyticsCache {

    private final StringRedisTemplate redis;

    public Optional<String> find(String scope, String report) {
        return Optional.ofNullable(redis.opsForValue().get(RedisKeys.analytics(scope, report)));
    }

    public void save(String scope, String report, String json) {
        redis.opsForValue().set(RedisKeys.analytics(scope, report), json, RedisKeys.ANALYTICS_TTL);
    }
}

