package org.unipi.adopet.repository.redis;

import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** adopet:animal:{id} - the public part of the animal page, as JSON. */
@Component
@RequiredArgsConstructor
public class AnimalCache {

    private final StringRedisTemplate redis;

    public Optional<String> find(String animalId) {
        return SafeCache.read(
                () -> Optional.ofNullable(redis.opsForValue().get(RedisKeys.animal(animalId))),
                Optional.empty());
    }

    public void save(String animalId, String json) {
        SafeCache.write(() -> redis.opsForValue().set(RedisKeys.animal(animalId), json, RedisKeys.ANIMAL_TTL));
    }

    public void evict(String animalId) {
        SafeCache.write(() -> redis.delete(RedisKeys.animal(animalId)));
    }
}
