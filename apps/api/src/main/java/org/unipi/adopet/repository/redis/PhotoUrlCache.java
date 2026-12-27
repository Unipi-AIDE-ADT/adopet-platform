package org.unipi.adopet.repository.redis;

public class PhotoUrlCache {
    
}

// package org.unipi.adopet.repository.redis;

// import java.util.function.Supplier;

// import lombok.RequiredArgsConstructor;
// import org.springframework.data.redis.core.StringRedisTemplate;
// import org.springframework.stereotype.Component;

// /** adopet:photo:{objectKey} - a pre-signed MinIO link, cached 15 minutes. */
// @Component
// @RequiredArgsConstructor
// public class PhotoUrlCache {

//     private final StringRedisTemplate redis;

//     public String getOrCreate(String objectKey, Supplier<String> create) {
//         String key = RedisKeys.photo(objectKey);
//         String cached = redis.opsForValue().get(key);
//         if (cached != null) {
//             return cached;
//         }
//         String url = create.get();
//         redis.opsForValue().set(key, url, RedisKeys.PHOTO_URL_TTL);
//         return url;
//     }

//     public void evict(String objectKey) {
//         redis.delete(RedisKeys.photo(objectKey));
//     }
// }
