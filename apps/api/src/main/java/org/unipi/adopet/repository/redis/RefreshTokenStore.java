package org.unipi.adopet.repository.redis;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import org.unipi.adopet.config.JwtProperties;

/** Refresh tokens: adopet:refresh:{hash of the token} holds the user id. Redis never sees the token itself. */
@Repository
@RequiredArgsConstructor
public class RefreshTokenStore {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final StringRedisTemplate redis;
    private final JwtProperties properties;

    public String create(String userId) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        redis.opsForValue().set(key(token), userId, properties.refreshTtl());
        return token;
    }

    public Optional<String> findUserId(String token) {
        return Optional.ofNullable(redis.opsForValue().get(key(token)));
    }

    public void delete(String token) {
        redis.delete(key(token));
    }

    private static String key(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return RedisKeys.refreshToken(HexFormat.of().formatHex(hash));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
