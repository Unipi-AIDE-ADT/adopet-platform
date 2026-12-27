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
        return Optional.ofNullable(redis.opsForValue().get(RedisKeys.animal(animalId)));
    }

    public void save(String animalId, String json) {
        redis.opsForValue().set(RedisKeys.animal(animalId), json, RedisKeys.ANIMAL_TTL);
    }

    public void evict(String animalId) {
        redis.delete(RedisKeys.animal(animalId));
    }
}
