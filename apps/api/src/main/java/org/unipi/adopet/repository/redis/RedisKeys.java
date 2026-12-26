package org.unipi.adopet.repository.redis;

/** Every Redis key pattern, in one place. */
public final class RedisKeys {

    /** Namespace of every key, so Adopet can share a Redis server with other applications. */
    private static final String PREFIX = "adopet:";

    private RedisKeys() {
    }

    public static String refreshToken(String tokenHash) {
        return PREFIX + "refresh:" + tokenHash;
    }
}
